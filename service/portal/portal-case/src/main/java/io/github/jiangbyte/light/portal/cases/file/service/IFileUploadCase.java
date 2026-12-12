package io.github.jiangbyte.light.portal.cases.file.service;

import io.github.jiangbyte.light.portal.api.file.dto.FilePutPartResp;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadAbortReq;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadCompleteReq;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadCompleteResp;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadInitReq;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadInitResp;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadPartUrlReq;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadPartUrlResp;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadPartsResp;

/**
 * 门户分片上传用例契约。
 */
public interface IFileUploadCase {

    /**
     * 初始化分片上传：服务端生成 object_key，登记会话（磁盘 + DB）。
     */
    FileUploadInitResp init(FileUploadInitReq req);

    /**
     * 取消分片上传：先 CAS 抢状态再清理（本地目录 / S3 multipart）。
     */
    void abort(FileUploadAbortReq req);

    /**
     * 直传分片（PUT 二进制体，需登录且为会话归属人）。
     */
    FilePutPartResp putPart(String objectKey, String uploadId, String partNumber, byte[] body);

    /**
     * 生成分片签名上传 URL（upload_via=signed_url 流程；S3 走预签名直传）。
     */
    FileUploadPartUrlResp partUrl(FileUploadPartUrlReq req);

    /**
     * 已上传分片列表（按分片号升序）。
     */
    FileUploadPartsResp listParts(String objectKey, String uploadId);

    /**
     * 完成分片上传：归属校验 → 存储合并（事务外）→ 短事务写元数据 + CAS。
     */
    FileUploadCompleteResp complete(FileUploadCompleteReq req);

    /**
     * 过期上传会话 GC（对齐 gozero StartExpiredGC）。
     */
    int gcExpired();

    /**
     * 签名 PUT 落地分片：key 为 .uploads/{uploadId}/parts/{n}.bin 时按分片写入。
     */
    boolean writeSignedPartIfMatch(String key, byte[] body);
}
