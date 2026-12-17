package io.github.jiangbyte.light.portal.api.file;

import io.github.jiangbyte.light.portal.api.file.result.FilePutPartResult;
import io.github.jiangbyte.light.portal.api.file.param.FileUploadAbortParam;
import io.github.jiangbyte.light.portal.api.file.param.FileUploadCompleteParam;
import io.github.jiangbyte.light.portal.api.file.result.FileUploadCompleteResult;
import io.github.jiangbyte.light.portal.api.file.param.FileUploadInitParam;
import io.github.jiangbyte.light.portal.api.file.result.FileUploadInitResult;
import io.github.jiangbyte.light.portal.api.file.param.FileUploadPartUrlParam;
import io.github.jiangbyte.light.portal.api.file.result.FileUploadPartUrlResult;
import io.github.jiangbyte.light.portal.api.file.result.FileUploadPartsResult;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 门户分片上传 HTTP 契约：init / abort / complete / part / part-url / parts。
 */
public interface IFileUploadApi {

    /**
     * 初始化分片上传。
     */
    ApiResponse<FileUploadInitResult> init(FileUploadInitParam req);

    /**
     * 取消分片上传。
     */
    ApiResponse<Void> abort(FileUploadAbortParam req);

    /**
     * 完成分片上传。
     */
    ApiResponse<FileUploadCompleteResult> complete(FileUploadCompleteParam req);

    /**
     * 直传分片（请求体为二进制）。
     */
    ApiResponse<FilePutPartResult> putPart(
            String key, String uploadId, String partNumber, byte[] body);

    /**
     * 获取分片签名上传 URL。
     */
    ApiResponse<FileUploadPartUrlResult> partUrl(FileUploadPartUrlParam req);

    /**
     * 已上传分片列表。
     */
    ApiResponse<FileUploadPartsResult> parts(String objectKey, String uploadId);
}
