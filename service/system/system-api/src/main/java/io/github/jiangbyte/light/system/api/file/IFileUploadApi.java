package io.github.jiangbyte.light.system.api.file;

import io.github.jiangbyte.light.system.api.file.result.FilePutPartResult;
import io.github.jiangbyte.light.system.api.file.param.FileUploadAbortParam;
import io.github.jiangbyte.light.system.api.file.param.FileUploadCompleteParam;
import io.github.jiangbyte.light.system.api.file.result.FileUploadCompleteResult;
import io.github.jiangbyte.light.system.api.file.param.FileUploadInitParam;
import io.github.jiangbyte.light.system.api.file.result.FileUploadInitResult;
import io.github.jiangbyte.light.system.api.file.param.FileUploadPartUrlParam;
import io.github.jiangbyte.light.system.api.file.result.FileUploadPartUrlResult;
import io.github.jiangbyte.light.system.api.file.result.FileUploadPartsResult;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 分片上传 HTTP 契约：init / abort / complete / part(PUT) / part/url / parts。
 */
public interface IFileUploadApi {

    /**
     * POST /api/v1/file/upload/init
     */
    ApiResponse<FileUploadInitResult> init(FileUploadInitParam req);

    /**
     * POST /api/v1/file/upload/abort
     */
    ApiResponse<Void> abort(FileUploadAbortParam req);

    /**
     * POST /api/v1/file/upload/complete
     */
    ApiResponse<FileUploadCompleteResult> complete(FileUploadCompleteParam req);

    /**
     * PUT /api/v1/file/upload/part
     */
    ApiResponse<FilePutPartResult> putPart(
            String objectKey, String uploadId, String partNumber, byte[] body);

    /**
     * POST /api/v1/file/upload/part/url
     */
    ApiResponse<FileUploadPartUrlResult> partUrl(FileUploadPartUrlParam req);

    /**
     * GET /api/v1/file/upload/parts
     */
    ApiResponse<FileUploadPartsResult> parts(String objectKey, String uploadId);
}
