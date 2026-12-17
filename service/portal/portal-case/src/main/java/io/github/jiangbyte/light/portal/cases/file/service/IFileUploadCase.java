package io.github.jiangbyte.light.portal.cases.file.service;

import io.github.jiangbyte.light.portal.api.file.result.FilePutPartResult;
import io.github.jiangbyte.light.portal.api.file.param.FileUploadAbortParam;
import io.github.jiangbyte.light.portal.api.file.param.FileUploadCompleteParam;
import io.github.jiangbyte.light.portal.api.file.result.FileUploadCompleteResult;
import io.github.jiangbyte.light.portal.api.file.param.FileUploadInitParam;
import io.github.jiangbyte.light.portal.api.file.result.FileUploadInitResult;
import io.github.jiangbyte.light.portal.api.file.param.FileUploadPartUrlParam;
import io.github.jiangbyte.light.portal.api.file.result.FileUploadPartUrlResult;
import io.github.jiangbyte.light.portal.api.file.result.FileUploadPartsResult;

/**
 * 门户分片上传用例契约。
 */
public interface IFileUploadCase {

    /**
     * 初始化分片上传：服务端生成 object_key，登记会话（磁盘 + DB）。
     */
    FileUploadInitResult init(FileUploadInitParam req);

    /**
     * 取消分片上传：先 CAS 抢状态再清理（本地目录 / S3 multipart）。
     */
    void abort(FileUploadAbortParam req);

    /**
     * 直传分片（PUT 二进制体，需登录且为会话归属人）。
     */
    FilePutPartResult putPart(String objectKey, String uploadId, String partNumber, byte[] body);

    /**
     * 生成分片签名上传 URL（upload_via=signed_url 流程；S3 走预签名直传）。
     */
    FileUploadPartUrlResult partUrl(FileUploadPartUrlParam req);

    /**
     * 已上传分片列表（按分片号升序）。
     */
    FileUploadPartsResult listParts(String objectKey, String uploadId);

    /**
     * 完成分片上传：归属校验 → 存储合并（事务外）→ 短事务写元数据 + CAS。
     */
    FileUploadCompleteResult complete(FileUploadCompleteParam req);

    /**
     * 过期上传会话 GC（对齐 gozero StartExpiredGC）。
     */
    int gcExpired();

    /**
     * 签名 PUT 落地分片：key 为 .uploads/{uploadId}/parts/{n}.bin 时按分片写入。
     */
    boolean writeSignedPartIfMatch(String key, byte[] body);
}
