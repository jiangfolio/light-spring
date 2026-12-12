package io.github.jiangbyte.light.system.cases.file.service;

import io.github.jiangbyte.light.system.api.file.dto.FilePutPartResp;
import io.github.jiangbyte.light.system.api.file.dto.FileUploadAbortReq;
import io.github.jiangbyte.light.system.api.file.dto.FileUploadCompleteReq;
import io.github.jiangbyte.light.system.api.file.dto.FileUploadCompleteResp;
import io.github.jiangbyte.light.system.api.file.dto.FileUploadInitReq;
import io.github.jiangbyte.light.system.api.file.dto.FileUploadInitResp;
import io.github.jiangbyte.light.system.api.file.dto.FileUploadPartUrlReq;
import io.github.jiangbyte.light.system.api.file.dto.FileUploadPartUrlResp;
import io.github.jiangbyte.light.system.api.file.dto.FileUploadPartsResp;

/**
 * 系统分片上传用例契约。
 */
public interface IFileUploadCase {

    /**
     * 初始化分片上传：服务端生成 object_key，登记会话（磁盘 + DB）。
     */
    FileUploadInitResp init(FileUploadInitReq req);

    /**
     * 中止上传：删除会话目录并登记 ABORTED。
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
     * 查询已上传分片列表。
     */
    FileUploadPartsResp listParts(String objectKey, String uploadId);

    /**
     * 完成上传：校验分片、合并对象、写入元数据并登记完成。
     */
    FileUploadCompleteResp complete(FileUploadCompleteReq req);

    /**
     * 过期上传会话 GC：DB 先 CAS→ABORTED，再清磁盘；最后扫孤儿目录。
     */
    int gcExpired();

    /**
     * 签名 PUT 落地分片：key 为 .uploads/{uploadId}/parts/{n}.bin 时按分片写入。
     */
    boolean writeSignedPartIfMatch(String key, byte[] body);
}
