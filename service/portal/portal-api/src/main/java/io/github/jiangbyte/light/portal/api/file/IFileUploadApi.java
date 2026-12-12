package io.github.jiangbyte.light.portal.api.file;

import io.github.jiangbyte.light.portal.api.file.dto.FilePutPartResp;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadAbortReq;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadCompleteReq;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadCompleteResp;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadInitReq;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadInitResp;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadPartUrlReq;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadPartUrlResp;
import io.github.jiangbyte.light.portal.api.file.dto.FileUploadPartsResp;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 门户分片上传 HTTP 契约：init / abort / complete / part / part-url / parts。
 */
public interface IFileUploadApi {

    /**
     * 初始化分片上传。
     */
    ApiResponse<FileUploadInitResp> init(FileUploadInitReq req);

    /**
     * 取消分片上传。
     */
    ApiResponse<Void> abort(FileUploadAbortReq req);

    /**
     * 完成分片上传。
     */
    ApiResponse<FileUploadCompleteResp> complete(FileUploadCompleteReq req);

    /**
     * 直传分片（请求体为二进制）。
     */
    ApiResponse<FilePutPartResp> putPart(
            String key, String uploadId, String partNumber, byte[] body);

    /**
     * 获取分片签名上传 URL。
     */
    ApiResponse<FileUploadPartUrlResp> partUrl(FileUploadPartUrlReq req);

    /**
     * 已上传分片列表。
     */
    ApiResponse<FileUploadPartsResp> parts(String objectKey, String uploadId);
}
