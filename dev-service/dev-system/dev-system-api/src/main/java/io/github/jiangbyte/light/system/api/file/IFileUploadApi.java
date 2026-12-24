package io.github.jiangbyte.light.system.api.file;

import io.github.jiangbyte.light.system.api.file.result.FilePutPartResult;
import io.github.jiangbyte.light.system.api.file.param.FileUploadAbortParam;
import io.github.jiangbyte.light.system.api.file.param.FileUploadCompleteParam;
import io.github.jiangbyte.light.system.api.file.result.FileUploadCompleteResult;
import io.github.jiangbyte.light.system.api.file.param.FileUploadInitParam;
import io.github.jiangbyte.light.system.api.file.result.FileUploadInitResult;
import io.github.jiangbyte.light.system.api.file.param.FileUploadPartParam;
import io.github.jiangbyte.light.system.api.file.param.FileUploadPartUrlParam;
import io.github.jiangbyte.light.system.api.file.result.FileUploadPartUrlResult;
import io.github.jiangbyte.light.system.api.file.param.FileUploadPartsParam;
import io.github.jiangbyte.light.system.api.file.result.FileUploadPartsResult;
import io.github.jiangbyte.light.shared.core.response.Result;

/**
 * 分片上传 HTTP 契约：init / abort / complete / part(PUT) / part/url / parts。
 */
public interface IFileUploadApi {

    /**
     * POST /api/v1/file/upload/init
     */
    Result<FileUploadInitResult> init(FileUploadInitParam req);

    /**
     * POST /api/v1/file/upload/abort
     */
    Result<Void> abort(FileUploadAbortParam req);

    /**
     * POST /api/v1/file/upload/complete
     */
    Result<FileUploadCompleteResult> complete(FileUploadCompleteParam req);

    /**
     * PUT /api/v1/file/upload/part
     */
    Result<FilePutPartResult> putPart(FileUploadPartParam query, byte[] body);

    /**
     * POST /api/v1/file/upload/part/url
     */
    Result<FileUploadPartUrlResult> partUrl(FileUploadPartUrlParam req);

    /**
     * GET /api/v1/file/upload/parts
     */
    Result<FileUploadPartsResult> parts(FileUploadPartsParam query);
}
