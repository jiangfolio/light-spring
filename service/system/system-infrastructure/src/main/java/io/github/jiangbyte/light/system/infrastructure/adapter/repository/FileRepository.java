package io.github.jiangbyte.light.system.infrastructure.adapter.repository;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.system.domain.file.adapter.repository.IFileRepository;
import io.github.jiangbyte.light.system.domain.file.model.entity.BizFileEntity;
import io.github.jiangbyte.light.system.domain.file.model.entity.SysFileEntity;
import io.github.jiangbyte.light.system.domain.file.model.entity.SysFileUploadEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.file.BizFileMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.file.SysFileMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.file.SysFileUploadMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.file.po.BizFile;
import io.github.jiangbyte.light.system.infrastructure.dao.file.po.SysFile;
import io.github.jiangbyte.light.system.infrastructure.dao.file.po.SysFileUpload;
import io.github.jiangbyte.light.types.page.PageResult;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 文件仓储实现：sys_file / biz_file 元数据与 sys_file_upload 会话的 MyBatis-Plus 落地。
 */
@Repository
@RequiredArgsConstructor
public class FileRepository implements IFileRepository {

    private static final int CHUNK = 500;

    private final SysFileMapper sysFileMapper;
    private final BizFileMapper bizFileMapper;
    private final SysFileUploadMapper sysFileUploadMapper;

    @Override
    public long save(SysFileEntity file) {
        SysFile po = BeanUtil.toBean(file, SysFile.class);
        sysFileMapper.insert(po);
        return po.getId();
    }

    @Override
    public void update(SysFileEntity file) {
        sysFileMapper.updateById(BeanUtil.toBean(file, SysFile.class));
    }

    @Override
    public SysFileEntity findSysById(long id) {
        SysFile po = sysFileMapper.selectById(id);
        return po == null ? null : BeanUtil.toBean(po, SysFileEntity.class);
    }

    @Override
    public SysFileEntity findSysByObjectKey(String objectKey) {
        SysFile po =
                sysFileMapper.selectOne(
                        new LambdaQueryWrapper<SysFile>().eq(SysFile::getObjectKey, objectKey));
        return po == null ? null : BeanUtil.toBean(po, SysFileEntity.class);
    }

    @Override
    public List<SysFileEntity> findSysByIds(List<Long> ids) {
        List<SysFileEntity> result = new ArrayList<>();
        for (int i = 0; i < ids.size(); i += CHUNK) {
            List<Long> chunk = ids.subList(i, Math.min(i + CHUNK, ids.size()));
            sysFileMapper.selectByIds(chunk).forEach(po -> result.add(BeanUtil.toBean(po, SysFileEntity.class)));
        }
        return result;
    }

    @Override
    public PageResult<SysFileEntity> pageSys(
            long page,
            long pageSize,
            String originalName,
            String objectKey,
            String bizType,
            Long createdBy) {
        LambdaQueryWrapper<SysFile> wrapper =
                new LambdaQueryWrapper<SysFile>()
                        .like(
                                StrUtil.isNotBlank(originalName),
                                SysFile::getOriginalName,
                                StrUtil.trimToEmpty(originalName))
                        .like(
                                StrUtil.isNotBlank(objectKey),
                                SysFile::getObjectKey,
                                StrUtil.trimToEmpty(objectKey))
                        .eq(
                                StrUtil.isNotBlank(bizType),
                                SysFile::getBizType,
                                StrUtil.trimToEmpty(bizType))
                        .eq(createdBy != null, SysFile::getCreatedBy, createdBy)
                        .orderByDesc(SysFile::getId);
        Page<SysFile> result = sysFileMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(po -> BeanUtil.toBean(po, SysFileEntity.class)).toList(),
                page,
                pageSize,
                result.getTotal());
    }

    @Override
    public void deleteSysByIds(List<Long> ids) {
        for (int i = 0; i < ids.size(); i += CHUNK) {
            sysFileMapper.deleteByIds(ids.subList(i, Math.min(i + CHUNK, ids.size())));
        }
    }

    @Override
    public BizFileEntity findBizById(long id) {
        BizFile po = bizFileMapper.selectById(id);
        return po == null ? null : BeanUtil.toBean(po, BizFileEntity.class);
    }

    @Override
    public List<BizFileEntity> findBizByIds(List<Long> ids) {
        List<BizFileEntity> result = new ArrayList<>();
        for (int i = 0; i < ids.size(); i += CHUNK) {
            List<Long> chunk = ids.subList(i, Math.min(i + CHUNK, ids.size()));
            bizFileMapper.selectByIds(chunk).forEach(po -> result.add(BeanUtil.toBean(po, BizFileEntity.class)));
        }
        return result;
    }

    @Override
    public PageResult<BizFileEntity> pageBiz(
            long page, long pageSize, String originalName, String objectKey, String bizType) {
        LambdaQueryWrapper<BizFile> wrapper =
                new LambdaQueryWrapper<BizFile>()
                        .like(
                                StrUtil.isNotBlank(originalName),
                                BizFile::getOriginalName,
                                StrUtil.trimToEmpty(originalName))
                        .like(
                                StrUtil.isNotBlank(objectKey),
                                BizFile::getObjectKey,
                                StrUtil.trimToEmpty(objectKey))
                        .eq(
                                StrUtil.isNotBlank(bizType),
                                BizFile::getBizType,
                                StrUtil.trimToEmpty(bizType))
                        .orderByDesc(BizFile::getId);
        Page<BizFile> result = bizFileMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(po -> BeanUtil.toBean(po, BizFileEntity.class)).toList(),
                page,
                pageSize,
                result.getTotal());
    }

    @Override
    public void deleteBizByIds(List<Long> ids) {
        for (int i = 0; i < ids.size(); i += CHUNK) {
            bizFileMapper.deleteByIds(ids.subList(i, Math.min(i + CHUNK, ids.size())));
        }
    }

    @Override
    public long saveUpload(SysFileUploadEntity upload) {
        SysFileUpload po = BeanUtil.toBean(upload, SysFileUpload.class);
        sysFileUploadMapper.insert(po);
        return po.getId();
    }

    @Override
    public SysFileUploadEntity findUploadByUploadId(String uploadId) {
        SysFileUpload po =
                sysFileUploadMapper.selectOne(
                        new LambdaQueryWrapper<SysFileUpload>()
                                .eq(SysFileUpload::getUploadId, uploadId));
        return po == null ? null : BeanUtil.toBean(po, SysFileUploadEntity.class);
    }

    @Override
    public boolean casUploadStatus(String uploadId, int from, int to) {
        int rows =
                sysFileUploadMapper.update(
                        null,
                        new LambdaUpdateWrapper<SysFileUpload>()
                                .eq(SysFileUpload::getUploadId, uploadId)
                                .eq(SysFileUpload::getStatus, from)
                                .set(SysFileUpload::getStatus, to)
                                .set(SysFileUpload::getUpdatedAt, LocalDateTime.now()));
        return rows == 1;
    }

    @Override
    public List<SysFileUploadEntity> findExpiredUploading(LocalDateTime now, int limit) {
        int capped = Math.max(limit, 1);
        return sysFileUploadMapper
                .selectPage(
                        new Page<>(1, capped, false),
                        new LambdaQueryWrapper<SysFileUpload>()
                                .eq(
                                        SysFileUpload::getStatus,
                                        SysFileUploadEntity.STATUS_UPLOADING)
                                .lt(SysFileUpload::getExpireAt, now))
                .getRecords()
                .stream()
                .map(po -> BeanUtil.toBean(po, SysFileUploadEntity.class))
                .toList();
    }

    @Override
    public void deleteUploadByUploadId(String uploadId) {
        sysFileUploadMapper.delete(
                new LambdaQueryWrapper<SysFileUpload>()
                        .eq(SysFileUpload::getUploadId, uploadId));
    }
}
