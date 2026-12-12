package io.github.jiangbyte.light.system.domain.file.adapter.repository;

import io.github.jiangbyte.light.system.domain.file.model.entity.BizFileEntity;
import io.github.jiangbyte.light.system.domain.file.model.entity.SysFileEntity;
import io.github.jiangbyte.light.system.domain.file.model.entity.SysFileUploadEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文件仓储端口：系统文件 / 业务文件元数据与分片上传会话的持久化。
 *
 * <p>分片内容本身属于对象存储（StorageManager），不在本端口范围内。
 */
public interface IFileRepository {

    /** 新增系统文件元数据，返回自增主键。 */
    long save(SysFileEntity file);

    /** 按主键整行更新系统文件元数据。 */
    void update(SysFileEntity file);

    SysFileEntity findSysById(long id);

    SysFileEntity findSysByObjectKey(String objectKey);

    List<SysFileEntity> findSysByIds(List<Long> ids);

    /**
     * 系统文件分页：可选文件名 / object_key / 业务类型模糊或精确过滤，createdBy 非空时仅本人上传。
     */
    PageResult<SysFileEntity> pageSys(
            long page,
            long pageSize,
            String originalName,
            String objectKey,
            String bizType,
            Long createdBy);

    void deleteSysByIds(List<Long> ids);

    BizFileEntity findBizById(long id);

    List<BizFileEntity> findBizByIds(List<Long> ids);

    PageResult<BizFileEntity> pageBiz(
            long page, long pageSize, String originalName, String objectKey, String bizType);

    void deleteBizByIds(List<Long> ids);

    /** 新增上传会话。 */
    long saveUpload(SysFileUploadEntity upload);

    SysFileUploadEntity findUploadByUploadId(String uploadId);

    /** 上传会话状态 CAS：仅当当前 status=from 时更新为 to。 */
    boolean casUploadStatus(String uploadId, int from, int to);

    /** 捞取已过期仍处于 UPLOADING 的会话（expireAt < now）。 */
    List<SysFileUploadEntity> findExpiredUploading(LocalDateTime now, int limit);

    void deleteUploadByUploadId(String uploadId);
}
