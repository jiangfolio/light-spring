package io.github.jiangbyte.light.system.modular.file.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.page.PageParam;
import io.github.jiangbyte.light.common.storage.StorageManager;
import io.github.jiangbyte.light.system.core.support.DataScopeSupport;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.modular.file.param.FileDeleteParam;
import io.github.jiangbyte.light.system.modular.file.param.FileDetailParam;
import io.github.jiangbyte.light.system.modular.file.param.FilePageParam;
import io.github.jiangbyte.light.system.modular.file.result.FileResult;
import io.github.jiangbyte.light.system.modular.file.result.FilePageResult;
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
    /**
     * 分页列表：biz 有权限即可看全量；sys 非全局仅看本人上传。
     */
    public FilePageResult page(FilePageParam query) {
        // 1. 解析分页与来源
        PageParam.ResolvedPage p = PageParam.of(query.getPage(), query.getPage_size());
        String src = normalizeSource(query.getSource());
        String originalName = query.getOriginal_name();
        String objectKey = query.getObject_key();
        String bizType = query.getBiz_type();
        // 2. 按来源查表
        FilePageResult resp = new FilePageResult();
        resp.setPage(p.page());
        resp.setPageSize(p.pageSize());
        List<FileResult> items = new ArrayList<>();
        if (SOURCE_BIZ.equals(src)) {
            LambdaQueryWrapper<BizFile> q = new LambdaQueryWrapper<>();
            applyBizFilters(q, originalName, objectKey, bizType);
            q.orderByDesc(BizFile::getId);
            Page<BizFile> result = bizFileMapper.selectPage(new Page<>(p.page(), p.pageSize()), q);
            for (BizFile row : result.getRecords()) {
                items.add(toBizFileResult(row));
            }
            resp.setTotal(result.getTotal());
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
                items.add(toSysFileResult(row));
            }
            resp.setTotal(result.getTotal());
        }
        resp.setItems(items);
        return resp;
    }

    /**
     * 详情：sys 非属主且非全局 → 403。
     */
    public FileResult detail(FileDetailParam query) {
        long fileId = query.getId();
        String src = normalizeSource(query.getSource());
        if (SOURCE_BIZ.equals(src)) {
            BizFile row = bizFileMapper.selectById(fileId);
            if (row == null) {
                throw BizException.of(404, "文件不存在");
            }
            return toBizFileResult(row);
        }
        SysFile row = sysFileMapper.selectById(fileId);
        if (row == null) {
            throw BizException.of(404, "文件不存在");
        }
        dataScopeSupport.assertAllowSysFile(row.getCreatedBy() == null ? 0 : row.getCreatedBy());
        return toSysFileResult(row);
    }

    /**
     * 硬删：删对象存储 + 元数据行（按批，≤1000）。
     */
    public void delete(FileDeleteParam req) {
        // 1. 校验入参
        String src = normalizeSource(req.getSource());
        List<Long> ids = req.getIds();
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
    public String requireObjectKey(Long id, String source) {
        long fileId = id;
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

    /**
     * 系统文件元数据 → 出站 DTO（来源标记、缺省字段、公开 URL）。
     */
    private FileResult toSysFileResult(SysFile row) {
        // 1. 拷贝同名字段
        FileResult info = BeanUtil.toBean(row, FileResult.class);
        // 2. 补齐来源、字符串缺省与数值缺省
        info.setSource(SOURCE_SYS);
        applyFileDefaults(info, row.getObjectKey());
        return info;
    }

    /**
     * 业务文件元数据 → 出站 DTO（来源标记、缺省字段、公开 URL）。
     */
    private FileResult toBizFileResult(BizFile row) {
        FileResult info = BeanUtil.toBean(row, FileResult.class);
        info.setSource(SOURCE_BIZ);
        applyFileDefaults(info, row.getObjectKey());
        return info;
    }

    private void applyFileDefaults(FileResult info, String objectKey) {
        info.setSizeBytes(info.getSizeBytes() == null ? 0L : info.getSizeBytes());
        info.setChunkCount(info.getChunkCount() == null ? 0 : info.getChunkCount());
        info.setBizId(info.getBizId() == null ? 0L : info.getBizId());
        info.setCreatedBy(info.getCreatedBy() == null ? 0L : info.getCreatedBy());
        info.setUpdatedBy(info.getUpdatedBy() == null ? 0L : info.getUpdatedBy());
        info.setMerkleSha256(StrUtil.blankToDefault(info.getMerkleSha256(), ""));
        info.setProvider(StrUtil.blankToDefault(info.getProvider(), ""));
        info.setAccessMode(StrUtil.blankToDefault(info.getAccessMode(), "private"));
        info.setBizType(StrUtil.blankToDefault(info.getBizType(), ""));
        info.setUrl(storageManager.settings().assemblePublicUrl(objectKey));
    }
}
