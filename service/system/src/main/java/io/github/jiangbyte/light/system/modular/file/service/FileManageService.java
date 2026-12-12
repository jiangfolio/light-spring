package io.github.jiangbyte.light.system.modular.file.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.page.PageQuery;
import io.github.jiangbyte.light.common.storage.StorageManager;
import io.github.jiangbyte.light.common.util.IdUtil;
import io.github.jiangbyte.light.system.core.support.DataScopeSupport;
import io.github.jiangbyte.light.system.modular.file.convert.FileInfoConvert;
import io.github.jiangbyte.light.system.modular.file.dto.FileDeleteReq;
import io.github.jiangbyte.light.system.modular.file.dto.FileInfo;
import io.github.jiangbyte.light.system.modular.file.dto.FilePageResp;
import io.github.jiangbyte.light.system.modular.file.entity.BizFile;
import io.github.jiangbyte.light.system.modular.file.entity.SysFile;
import io.github.jiangbyte.light.system.modular.file.mapper.BizFileMapper;
import io.github.jiangbyte.light.system.modular.file.mapper.SysFileMapper;

import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 管理端文件元数据：统一分页/详情/删除（source=sys|biz）。
 */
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
    private final FileInfoConvert fileInfoConvert;

    /**
     * 分页列表：biz 有权限即可看全量；sys 非全局仅看本人上传。
     */
    public FilePageResp page(
            String page,
            String pageSize,
            String source,
            String originalName,
            String objectKey,
            String bizType) {
        // 1. 解析分页与来源
        PageQuery.ResolvedPage p = PageQuery.of(page, pageSize);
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
                items.add(fileInfoConvert.toBizInfo(row));
            }
            resp.setTotal(String.valueOf(result.getTotal()));
        } else {
            LambdaQueryWrapper<SysFile> q = new LambdaQueryWrapper<>();
            applySysFilters(q, originalName, objectKey, bizType);
            // 非全局数据范围：仅本人上传
            DataScopeSupport.DataScopeResult scope = dataScopeSupport.resolve(CurrentUser.userId());
            if (!(scope instanceof DataScopeSupport.DataScopeResult.All)) {
                q.eq(SysFile::getCreatedBy, CurrentUser.userId());
            }
            q.orderByDesc(SysFile::getId);
            Page<SysFile> result = sysFileMapper.selectPage(new Page<>(p.page(), p.pageSize()), q);
            for (SysFile row : result.getRecords()) {
                items.add(fileInfoConvert.toSysInfo(row));
            }
            resp.setTotal(String.valueOf(result.getTotal()));
        }
        resp.setItems(items);
        return resp;
    }

    /**
     * 详情：sys 非属主且非全局 → 403。
     */
    public FileInfo detail(String id, String source) {
        long fileId = IdUtil.requireLong(id, "id");
        String src = normalizeSource(source);
        if (SOURCE_BIZ.equals(src)) {
            BizFile row = bizFileMapper.selectById(fileId);
            if (row == null) {
                throw BizException.of(404, "文件不存在");
            }
            return fileInfoConvert.toBizInfo(row);
        }
        SysFile row = sysFileMapper.selectById(fileId);
        if (row == null) {
            throw BizException.of(404, "文件不存在");
        }
        dataScopeSupport.assertAllowSysFile(row.getCreatedBy() == null ? 0 : row.getCreatedBy());
        return fileInfoConvert.toSysInfo(row);
    }

    /**
     * 硬删：删对象存储 + 元数据行（按批，≤1000）。
     */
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
        // 2. 按来源删对象与行；sys 须属主或全局（对齐 gozero AssertCanAccessSysFile）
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
                dataScopeSupport.assertAllowSysFile(row.getCreatedBy() == null ? 0 : row.getCreatedBy());
            }
            for (SysFile row : rows) {
                deleteObjectQuietly(row.getObjectKey());
            }
            if (!rows.isEmpty()) {
                sysFileMapper.deleteByIds(rows.stream().map(SysFile::getId).toList());
            }
        }
        io.github.jiangbyte.light.common.audit.AuditSummary.set("删除文件 " + ids.size() + " 个");
        log.info("文件已删除, source={}, count={}", src, ids.size());
    }

    /**
     * 按 id+source 解析 object_key（下载 URL 用）。
     */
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
        dataScopeSupport.assertAllowSysFile(row.getCreatedBy() == null ? 0 : row.getCreatedBy());
        return row.getObjectKey();
    }

    private void deleteObjectQuietly(String objectKey) {
        if (StrUtil.isBlank(objectKey)) {
            return;
        }
        try {
            if (storageManager.isS3()) {
                storageManager.s3().delete(objectKey);
            } else {
                FileUtil.del(storageManager.store().resolveObject(objectKey).toFile());
            }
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
}
