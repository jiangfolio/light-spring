package io.github.jiangbyte.light.portal.api.file;

import io.github.jiangbyte.light.portal.api.file.result.FilePutPartResult;
import io.github.jiangbyte.light.portal.api.file.param.FileUploadAbortParam;
import io.github.jiangbyte.light.portal.api.file.param.FileUploadCompleteParam;
import io.github.jiangbyte.light.portal.api.file.result.FileUploadCompleteResult;
import io.github.jiangbyte.light.portal.api.file.param.FileUploadInitParam;
import io.github.jiangbyte.light.portal.api.file.result.FileUploadInitResult;
import io.github.jiangbyte.light.portal.api.file.param.FileUploadPartParam;
import io.github.jiangbyte.light.portal.api.file.param.FileUploadPartUrlParam;
import io.github.jiangbyte.light.portal.api.file.result.FileUploadPartUrlResult;
import io.github.jiangbyte.light.portal.api.file.param.FileUploadPartsParam;
import io.github.jiangbyte.light.portal.api.file.result.FileUploadPartsResult;
import io.github.jiangbyte.light.shared.core.response.Result;

/**
 * 门户分片上传 HTTP 契约：init / abort / complete / part / part-url / parts。
 */
public interface IFileUploadApi {

    /**
     * 初始化分片上传。
     */
    Result<FileUploadInitResult> init(FileUploadInitParam req);

    /**
     * 取消分片上传。
     */
    Result<Void> abort(FileUploadAbortParam req);

    /**
     * 完成分片上传。
     */
    Result<FileUploadCompleteResult> complete(FileUploadCompleteParam req);

    /**
     * 直传分片（请求体为二进制）。
     */
    Result<FilePutPartResult> putPart(FileUploadPartParam query, byte[] body);

    /**
     * 获取分片签名上传 URL。
     */
    Result<FileUploadPartUrlResult> partUrl(FileUploadPartUrlParam req);

    /**
     * 已上传分片列表。
     */
    Result<FileUploadPartsResult> parts(FileUploadPartsParam query);
}
