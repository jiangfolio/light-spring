package com.jiangbyte.light.system.modular.file.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jiangbyte.light.common.exception.BizException;
import com.jiangbyte.light.common.page.PageQuery;
import com.jiangbyte.light.common.storage.StorageManager;
import com.jiangbyte.light.common.util.IdUtil;
import com.jiangbyte.light.system.core.support.CurrentUser;
import com.jiangbyte.light.system.core.support.DataScopeSupport;
import com.jiangbyte.light.system.core.support.DateText;
import com.jiangbyte.light.system.core.support.Pages;
import com.jiangbyte.light.system.modular.file.dto.FileDeleteReq;
import com.jiangbyte.light.system.modular.file.dto.FileInfo;
import com.jiangbyte.light.system.modular.file.dto.FilePageResp;
import com.jiangbyte.light.system.modular.file.entity.BizFile;
import com.jiangbyte.light.system.modular.file.entity.SysFile;
import com.jiangbyte.light.system.modular.file.mapper.BizFileMapper;
import com.jiangbyte.light.system.modular.file.mapper.SysFileMapper;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** 管理端文件元数据：统一分页/详情/删除（source=sys|biz）。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileManageService {

  public static final String SOURCE_SYS = "sys";
  public static final String SOURCE_BIZ = "biz";

  private final SysFileMapper sysFileMapper;
  private final BizFileMapper bizFileMapper;
  private final StorageManager storageManager;
  private final DataScopeSupport dataScopeSupport;

  /** 分页列表：biz 有权限即可看全量；sys 非全局仅看本人上传。 */
  public FilePageResp page(
      String page,
      String pageSize,
      String source,
      String originalName,
      String objectKey,
      String bizType) {
    // 1. 解析分页与来源
    PageQuery.ResolvedPage p = Pages.of(page, pageSize);
    String src = normalizeSource(source);
    // 2. 按来源查表
    FilePageResp resp = new FilePageResp();
    resp.setPage(String.valueOf(p.page()));
    resp.setPageSize(String.valueOf(p.pageSize()));
    List<FileInfo> items = new ArrayList<>();
    if (SOURCE_BIZ.equals(src)) {
      LambdaQueryWrapper<BizFile> q = new LambdaQueryWrapper<>();
      applyBizFilters(q, originalName, objectKey, bizType);
      q.orderByDesc(BizFile::getId);
      Page<BizFile> result = bizFileMapper.selectPage(new Page<>(p.page(), p.pageSize()), q);
      for (BizFile row : result.getRecords()) {
        items.add(toBizInfo(row));
      }
      resp.setTotal(String.valueOf(result.getTotal()));
    } else {
      LambdaQueryWrapper<SysFile> q = new LambdaQueryWrapper<>();
      applySysFilters(q, originalName, objectKey, bizType);
      // 非全局数据范围：仅本人上传
      DataScopeSupport.DataScopeResult scope = dataScopeSupport.resolve(CurrentUser.userId());
      if (!scope.all()) {
        q.eq(SysFile::getCreatedBy, CurrentUser.userId());
      }
      q.orderByDesc(SysFile::getId);
      Page<SysFile> result = sysFileMapper.selectPage(new Page<>(p.page(), p.pageSize()), q);
      for (SysFile row : result.getRecords()) {
        items.add(toSysInfo(row));
      }
      resp.setTotal(String.valueOf(result.getTotal()));
    }
    resp.setItems(items);
    return resp;
  }

  /** 详情：sys 非属主且非全局 → 403。 */
  public FileInfo detail(String id, String source) {
    long fileId = IdUtil.requireLong(id, "id");
    String src = normalizeSource(source);
    if (SOURCE_BIZ.equals(src)) {
      BizFile row = bizFileMapper.selectById(fileId);
      if (row == null) {
        throw BizException.of(404, "文件不存在");
      }
      return toBizInfo(row);
    }
    SysFile row = sysFileMapper.selectById(fileId);
    if (row == null) {
      throw BizException.of(404, "文件不存在");
    }
    dataScopeSupport.assertAllowSysFile(row.getCreatedBy() == null ? 0 : row.getCreatedBy());
    return toSysInfo(row);
  }

  /** 硬删：删对象存储 + 元数据行（按批，≤1000）。 */
  public void delete(FileDeleteReq req) {
    // 1. 校验入参
    if (req == null || req.getIds() == null || req.getIds().isEmpty()) {
      throw BizException.badRequest("ids 不能为空");
    }
    String src = normalizeSource(req.getSource());
    List<Long> ids = new ArrayList<>();
    for (String raw : req.getIds()) {
      ids.add(IdUtil.requireLong(raw, "ids"));
    }
    if (ids.size() > 1000) {
      throw BizException.badRequest("单次删除不能超过 1000 条");
    }
    // 2. 按来源删对象与行
    if (SOURCE_BIZ.equals(src)) {
      List<BizFile> rows = bizFileMapper.selectByIds(ids);
      for (BizFile row : rows) {
        deleteObjectQuietly(row.getObjectKey());
      }
      if (!rows.isEmpty()) {
        bizFileMapper.deleteByIds(rows.stream().map(BizFile::getId).toList());
      }
    } else {
      List<SysFile> rows = sysFileMapper.selectByIds(ids);
      for (SysFile row : rows) {
        deleteObjectQuietly(row.getObjectKey());
      }
      if (!rows.isEmpty()) {
        sysFileMapper.deleteByIds(rows.stream().map(SysFile::getId).toList());
      }
    }
    log.info("文件已删除, source={}, count={}", src, ids.size());
  }

  /** 按 id+source 解析 object_key（下载 URL 用）。 */
  public String requireObjectKey(String id, String source) {
    long fileId = IdUtil.requireLong(id, "id");
    String src = normalizeSource(source);
    if (SOURCE_BIZ.equals(src)) {
      BizFile row = bizFileMapper.selectById(fileId);
      if (row == null || StrUtil.isBlank(row.getObjectKey())) {
        throw BizException.of(404, "文件不存在");
      }
      return row.getObjectKey();
    }
    SysFile row = sysFileMapper.selectById(fileId);
    if (row == null || StrUtil.isBlank(row.getObjectKey())) {
      throw BizException.of(404, "文件不存在");
    }
    return row.getObjectKey();
  }

  private void deleteObjectQuietly(String objectKey) {
    if (StrUtil.isBlank(objectKey)) {
      return;
    }
    try {
      FileUtil.del(storageManager.store().resolveObject(objectKey).toFile());
    } catch (Exception ex) {
      log.warn("删除对象失败（继续删元数据）, key={}, err={}", objectKey, ex.getMessage());
    }
  }

  private String normalizeSource(String source) {
    String src = StrUtil.blankToDefault(StrUtil.trimToEmpty(source), SOURCE_SYS).toLowerCase();
    if (!SOURCE_SYS.equals(src) && !SOURCE_BIZ.equals(src)) {
      throw BizException.badRequest("source 无效，仅支持 sys|biz");
    }
    return src;
  }

  private void applySysFilters(
      LambdaQueryWrapper<SysFile> q, String originalName, String objectKey, String bizType) {
    if (StrUtil.isNotBlank(originalName)) {
      q.like(SysFile::getOriginalName, originalName.trim());
    }
    if (StrUtil.isNotBlank(objectKey)) {
      q.like(SysFile::getObjectKey, objectKey.trim());
    }
    if (StrUtil.isNotBlank(bizType)) {
      q.eq(SysFile::getBizType, bizType.trim());
    }
  }

  private void applyBizFilters(
      LambdaQueryWrapper<BizFile> q, String originalName, String objectKey, String bizType) {
    if (StrUtil.isNotBlank(originalName)) {
      q.like(BizFile::getOriginalName, originalName.trim());
    }
    if (StrUtil.isNotBlank(objectKey)) {
      q.like(BizFile::getObjectKey, objectKey.trim());
    }
    if (StrUtil.isNotBlank(bizType)) {
      q.eq(BizFile::getBizType, bizType.trim());
    }
  }

  private FileInfo toSysInfo(SysFile row) {
    FileInfo info = new FileInfo();
    info.setId(String.valueOf(row.getId()));
    info.setSource(SOURCE_SYS);
    info.setObjectKey(row.getObjectKey());
    info.setOriginalName(row.getOriginalName());
    info.setContentType(row.getContentType());
    info.setSizeBytes(String.valueOf(row.getSizeBytes() == null ? 0 : row.getSizeBytes()));
    info.setMerkleSha256(StrUtil.blankToDefault(row.getMerkleSha256(), ""));
    info.setChunkCount(String.valueOf(row.getChunkCount() == null ? 0 : row.getChunkCount()));
    info.setProvider(StrUtil.blankToDefault(row.getProvider(), ""));
    info.setAccessMode(StrUtil.blankToDefault(row.getAccessMode(), "private"));
    info.setBizType(StrUtil.blankToDefault(row.getBizType(), ""));
    info.setBizId(String.valueOf(row.getBizId() == null ? 0 : row.getBizId()));
    info.setUrl(storageManager.settings().assemblePublicUrl(row.getObjectKey()));
    info.setCreatedBy(String.valueOf(row.getCreatedBy() == null ? 0 : row.getCreatedBy()));
    info.setUpdatedBy(String.valueOf(row.getUpdatedBy() == null ? 0 : row.getUpdatedBy()));
    info.setCreatedAt(DateText.format(row.getCreatedAt()));
    info.setUpdatedAt(DateText.format(row.getUpdatedAt()));
    return info;
  }

  private FileInfo toBizInfo(BizFile row) {
    FileInfo info = new FileInfo();
    info.setId(String.valueOf(row.getId()));
    info.setSource(SOURCE_BIZ);
    info.setObjectKey(row.getObjectKey());
    info.setOriginalName(row.getOriginalName());
    info.setContentType(row.getContentType());
    info.setSizeBytes(String.valueOf(row.getSizeBytes() == null ? 0 : row.getSizeBytes()));
    info.setMerkleSha256(StrUtil.blankToDefault(row.getMerkleSha256(), ""));
    info.setChunkCount(String.valueOf(row.getChunkCount() == null ? 0 : row.getChunkCount()));
    info.setProvider(StrUtil.blankToDefault(row.getProvider(), ""));
    info.setAccessMode(StrUtil.blankToDefault(row.getAccessMode(), "private"));
    info.setBizType(StrUtil.blankToDefault(row.getBizType(), ""));
    info.setBizId(String.valueOf(row.getBizId() == null ? 0 : row.getBizId()));
    info.setUrl(storageManager.settings().assemblePublicUrl(row.getObjectKey()));
    info.setCreatedBy(String.valueOf(row.getCreatedBy() == null ? 0 : row.getCreatedBy()));
    info.setUpdatedBy(String.valueOf(row.getUpdatedBy() == null ? 0 : row.getUpdatedBy()));
    info.setCreatedAt(DateText.format(row.getCreatedAt()));
    info.setUpdatedAt(DateText.format(row.getUpdatedAt()));
    return info;
  }
}
