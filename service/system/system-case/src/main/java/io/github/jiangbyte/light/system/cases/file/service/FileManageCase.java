package io.github.jiangbyte.light.system.cases.file.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.infrastructure.storage.StorageManager;
import io.github.jiangbyte.light.system.api.file.param.FileDeleteParam;
import io.github.jiangbyte.light.system.api.file.result.FileResult;
import io.github.jiangbyte.light.system.api.file.result.FilePageResult;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.domain.file.adapter.repository.IFileRepository;
import io.github.jiangbyte.light.system.domain.file.model.entity.BizFileEntity;
import io.github.jiangbyte.light.system.domain.file.model.entity.SysFileEntity;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAuditPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IDataScopePort;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.types.page.PageParam;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 管理端文件元数据：统一分页/详情/删除（source=sys|biz）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileManageCase implements IFileManageCase {

    public static final String SOURCE_SYS = "sys";
    public static final String SOURCE_BIZ = "biz";

    private final IFileRepository repository;
    private final StorageManager storageManager;
    private final IDataScopePort dataScopeSupport;
    private final ICurrentUserPort currentUser;
    private final IAuditPort audit;

    /**
     * 分页列表：biz 有权限即可看全量；sys 非全局仅看本人上传。
     */
    @Override
    public FilePageResult page(
            Long page,
            Long pageSize,
            String source,
            String originalName,
            String objectKey,
            String bizType) {
        // 1. 解析分页与来源
        PageParam.ResolvedPage p = PageParam.of(page, pageSize);
        String src = normalizeSource(source);
        // 2. 按来源查表
        FilePageResult resp = new FilePageResult();
        resp.setPage(p.page());
        resp.setPageSize(p.pageSize());
        List<FileResult> items = new ArrayList<>();
        if (SOURCE_BIZ.equals(src)) {
            PageResult<BizFileEntity> result =
                    repository.pageBiz(p.page(), p.pageSize(), originalName, objectKey, bizType);
            for (BizFileEntity row : result.getItems()) {
                items.add(toBizInfo(row));
            }
            resp.setTotal(result.getTotal());
        } else {
            // 非全局数据范围：仅本人上传
            Long createdBy = null;
            IDataScopePort.DataScopeResult scope = dataScopeSupport.resolve(currentUser.userId());
            if (!(scope instanceof IDataScopePort.DataScopeResult.All)) {
                createdBy = currentUser.userId();
            }
            PageResult<SysFileEntity> result =
                    repository.pageSys(
                            p.page(), p.pageSize(), originalName, objectKey, bizType, createdBy);
            for (SysFileEntity row : result.getItems()) {
                items.add(toSysInfo(row));
            }
            resp.setTotal(result.getTotal());
        }
        resp.setItems(items);
        return resp;
    }

    /**
     * 详情：sys 非属主且非全局 → 403。
     */
    @Override
    public FileResult detail(String id, String source) {
        long fileId = Long.parseLong(id);
        String src = normalizeSource(source);
        if (SOURCE_BIZ.equals(src)) {
            BizFileEntity row = repository.findBizById(fileId);
            if (row == null) {
                throw BizException.of(404, "文件不存在");
            }
            return toBizInfo(row);
        }
        SysFileEntity row = repository.findSysById(fileId);
        if (row == null) {
            throw BizException.of(404, "文件不存在");
        }
        dataScopeSupport.assertAllowSysFile(row.getCreatedBy() == null ? 0 : row.getCreatedBy());
        return toSysInfo(row);
    }

    /**
     * 硬删：删对象存储 + 元数据行（按批，≤1000）。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(FileDeleteParam req) {
        // 1. 校验入参
        if (req == null || req.getIds() == null || req.getIds().isEmpty()) {
            throw BizException.badRequest("ids 不能为空");
        }
        String src = normalizeSource(req.getSource());
        List<Long> ids = new ArrayList<>(req.getIds());
        if (ids.size() > 1000) {
            throw BizException.badRequest("单次删除不能超过 1000 条");
        }
        // 2. 按来源删对象与行；sys 须属主或全局（对齐 gozero AssertCanAccessSysFile）
        if (SOURCE_BIZ.equals(src)) {
            List<BizFileEntity> rows = repository.findBizByIds(ids);
            for (BizFileEntity row : rows) {
                deleteObjectQuietly(row.getObjectKey());
            }
            if (!rows.isEmpty()) {
                repository.deleteBizByIds(rows.stream().map(BizFileEntity::getId).toList());
            }
        } else {
            List<SysFileEntity> rows = repository.findSysByIds(ids);
            for (SysFileEntity row : rows) {
                dataScopeSupport.assertAllowSysFile(row.getCreatedBy() == null ? 0 : row.getCreatedBy());
            }
            for (SysFileEntity row : rows) {
                deleteObjectQuietly(row.getObjectKey());
            }
            if (!rows.isEmpty()) {
                repository.deleteSysByIds(rows.stream().map(SysFileEntity::getId).toList());
            }
        }
        audit.setSummary("删除文件 " + ids.size() + " 个");
        log.info("文件已删除, source={}, count={}", src, ids.size());
    }

    /**
     * 按 id+source 解析 object_key（下载 URL 用）。
     */
    @Override
    public String requireObjectKey(String id, String source) {
        long fileId = Long.parseLong(id);
        String src = normalizeSource(source);
        if (SOURCE_BIZ.equals(src)) {
            BizFileEntity row = repository.findBizById(fileId);
            if (row == null || StrUtil.isBlank(row.getObjectKey())) {
                throw BizException.of(404, "文件不存在");
            }
            return row.getObjectKey();
        }
        SysFileEntity row = repository.findSysById(fileId);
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

    private FileResult toSysInfo(SysFileEntity row) {
        FileResult info = BeanUtil.toBean(row, FileResult.class);
        info.setSource(SOURCE_SYS);
        info.setMerkleSha256(StrUtil.blankToDefault(row.getMerkleSha256(), ""));
        info.setProvider(StrUtil.blankToDefault(row.getProvider(), ""));
        info.setAccessMode(StrUtil.blankToDefault(row.getAccessMode(), "private"));
        info.setBizType(StrUtil.blankToDefault(row.getBizType(), ""));
        info.setUrl(storageManager.settings().assemblePublicUrl(row.getObjectKey()));
        return info;
    }

    private FileResult toBizInfo(BizFileEntity row) {
        FileResult info = BeanUtil.toBean(row, FileResult.class);
        info.setSource(SOURCE_BIZ);
        info.setMerkleSha256(StrUtil.blankToDefault(row.getMerkleSha256(), ""));
        info.setProvider(StrUtil.blankToDefault(row.getProvider(), ""));
        info.setAccessMode(StrUtil.blankToDefault(row.getAccessMode(), "private"));
        info.setBizType(StrUtil.blankToDefault(row.getBizType(), ""));
        info.setUrl(storageManager.settings().assemblePublicUrl(row.getObjectKey()));
        return info;
    }

    private String normalizeSource(String source) {
        String src = StrUtil.blankToDefault(StrUtil.trimToEmpty(source), SOURCE_SYS).toLowerCase();
        if (!SOURCE_SYS.equals(src) && !SOURCE_BIZ.equals(src)) {
            throw BizException.badRequest("source 无效，仅支持 sys|biz");
        }
        return src;
    }
}
