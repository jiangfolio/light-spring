package io.github.jiangbyte.light.system.api.file;

import io.github.jiangbyte.light.system.api.file.dto.FilePutPartResp;
import io.github.jiangbyte.light.system.api.file.dto.FileUploadAbortReq;
import io.github.jiangbyte.light.system.api.file.dto.FileUploadCompleteReq;
import io.github.jiangbyte.light.system.api.file.dto.FileUploadCompleteResp;
import io.github.jiangbyte.light.system.api.file.dto.FileUploadInitReq;
import io.github.jiangbyte.light.system.api.file.dto.FileUploadInitResp;
import io.github.jiangbyte.light.system.api.file.dto.FileUploadPartUrlReq;
import io.github.jiangbyte.light.system.api.file.dto.FileUploadPartUrlResp;
import io.github.jiangbyte.light.system.api.file.dto.FileUploadPartsResp;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 分片上传 HTTP 契约：init / abort / complete / part(PUT) / part/url / parts。
 */
public interface IFileUploadApi {

    /**
     * POST /api/v1/file/upload/init
     */
    ApiResponse<FileUploadInitResp> init(FileUploadInitReq req);

    /**
     * POST /api/v1/file/upload/abort
     */
    ApiResponse<Void> abort(FileUploadAbortReq req);

    /**
     * POST /api/v1/file/upload/complete
     */
    ApiResponse<FileUploadCompleteResp> complete(FileUploadCompleteReq req);

    /**
     * PUT /api/v1/file/upload/part
     */
    ApiResponse<FilePutPartResp> putPart(
            String objectKey, String uploadId, String partNumber, byte[] body);

    /**
     * POST /api/v1/file/upload/part/url
     */
    ApiResponse<FileUploadPartUrlResp> partUrl(FileUploadPartUrlReq req);

    /**
     * GET /api/v1/file/upload/parts
     */
    ApiResponse<FileUploadPartsResp> parts(String objectKey, String uploadId);
}
