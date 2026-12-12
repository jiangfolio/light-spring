package io.github.jiangbyte.light.portal.infrastructure.adapter.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import io.github.jiangbyte.light.portal.domain.file.adapter.repository.IFileRepository;
import io.github.jiangbyte.light.portal.domain.file.model.entity.BizFileEntity;
import io.github.jiangbyte.light.portal.domain.file.model.entity.BizFileUploadEntity;
import io.github.jiangbyte.light.portal.infrastructure.convert.FilePoConvert;
import io.github.jiangbyte.light.portal.infrastructure.dao.file.BizFileMapper;
import io.github.jiangbyte.light.portal.infrastructure.dao.file.BizFileUploadMapper;
import io.github.jiangbyte.light.portal.infrastructure.dao.file.po.BizFile;
import io.github.jiangbyte.light.portal.infrastructure.dao.file.po.BizFileUpload;

import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 文件仓储实现：biz_file 元数据与 biz_file_upload 会话的 MyBatis-Plus 落地。
 */
@Repository
@RequiredArgsConstructor
public class FileRepository implements IFileRepository {

    private final BizFileMapper bizFileMapper;
    private final BizFileUploadMapper bizFileUploadMapper;
    private final FilePoConvert convert;

    @Override
    public long save(BizFileEntity file) {
        BizFile po = convert.toPo(file);
        bizFileMapper.insert(po);
        return po.getId();
    }

    @Override
    public void update(BizFileEntity file) {
        bizFileMapper.updateById(convert.toPo(file));
    }

    @Override
    public BizFileEntity findById(long id) {
        BizFile po = bizFileMapper.selectById(id);
        return po == null ? null : convert.toEntity(po);
    }

    @Override
    public BizFileEntity findByObjectKey(String objectKey) {
        BizFile po =
                bizFileMapper.selectOne(
                        new LambdaQueryWrapper<BizFile>()
                                .eq(BizFile::getObjectKey, objectKey)
                                .last("LIMIT 1"));
        return po == null ? null : convert.toEntity(po);
    }

    @Override
    public void deleteById(long id) {
        bizFileMapper.deleteById(id);
    }

    @Override
    public long saveUpload(BizFileUploadEntity upload) {
        BizFileUpload po = convert.toPo(upload);
        bizFileUploadMapper.insert(po);
        return po.getId();
    }

    @Override
    public BizFileUploadEntity findUploadByUploadId(String uploadId) {
        BizFileUpload po =
                bizFileUploadMapper.selectOne(
                        new LambdaQueryWrapper<BizFileUpload>()
                                .eq(BizFileUpload::getUploadId, uploadId));
        return po == null ? null : convert.toEntity(po);
    }

    @Override
    public boolean casUploadStatus(String uploadId, int from, int to) {
        int rows =
                bizFileUploadMapper.update(
                        null,
                        new LambdaUpdateWrapper<BizFileUpload>()
                                .eq(BizFileUpload::getUploadId, uploadId)
                                .eq(BizFileUpload::getStatus, from)
                                .set(BizFileUpload::getStatus, to)
                                .set(BizFileUpload::getUpdatedAt, LocalDateTime.now()));
        return rows == 1;
    }

    @Override
    public List<BizFileUploadEntity> findExpiredUploading(LocalDateTime now, int limit) {
        int capped = Math.max(limit, 1);
        return bizFileUploadMapper
                .selectList(
                        new LambdaQueryWrapper<BizFileUpload>()
                                .eq(
                                        BizFileUpload::getStatus,
                                        BizFileUploadEntity.STATUS_UPLOADING)
                                .lt(BizFileUpload::getExpireAt, now)
                                .last("LIMIT " + capped))
                .stream()
                .map(convert::toEntity)
                .toList();
    }

    @Override
    public void deleteUploadByUploadId(String uploadId) {
        bizFileUploadMapper.delete(
                new LambdaQueryWrapper<BizFileUpload>()
                        .eq(BizFileUpload::getUploadId, uploadId));
    }
}
