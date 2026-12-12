package io.github.jiangbyte.light.portal.domain.file.adapter.repository;

import io.github.jiangbyte.light.portal.domain.file.model.entity.BizFileEntity;
import io.github.jiangbyte.light.portal.domain.file.model.entity.BizFileUploadEntity;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文件仓储端口：业务文件元数据与分片上传会话的持久化。
 *
 * <p>分片内容本身属于对象存储（StorageManager），不在本端口范围内。
 */
public interface IFileRepository {

    /** 新增业务文件元数据，返回自增主键。 */
    long save(BizFileEntity file);

    /** 按主键整行更新业务文件元数据。 */
    void update(BizFileEntity file);

    BizFileEntity findById(long id);

    /** 按 object_key 查询元数据记录（唯一键，至多一条）。 */
    BizFileEntity findByObjectKey(String objectKey);

    void deleteById(long id);

    /** 新增上传会话，返回自增主键。 */
    long saveUpload(BizFileUploadEntity upload);

    BizFileUploadEntity findUploadByUploadId(String uploadId);

    /** 上传会话状态 CAS：仅当当前 status=from 时更新为 to。 */
    boolean casUploadStatus(String uploadId, int from, int to);

    /** 捞取已过期仍处于 UPLOADING 的会话（expireAt < now）。 */
    List<BizFileUploadEntity> findExpiredUploading(LocalDateTime now, int limit);

    void deleteUploadByUploadId(String uploadId);
}
