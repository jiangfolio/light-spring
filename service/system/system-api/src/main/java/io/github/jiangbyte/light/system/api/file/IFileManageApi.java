package io.github.jiangbyte.light.system.api.file;

import io.github.jiangbyte.light.system.api.file.param.FileDeleteParam;
import io.github.jiangbyte.light.system.api.file.result.FileResult;
import io.github.jiangbyte.light.system.api.file.result.FilePageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 管理端文件元数据 HTTP 契约：page / detail / delete。
 */
public interface IFileManageApi {

    /**
     * GET /api/v1/file/page
     */
    ApiResponse<FilePageResult> page(
            Long page,
            Long pageSize,
            String source,
            String originalName,
            String objectKey,
            String bizType);

    /**
     * GET /api/v1/file/detail
     */
    ApiResponse<FileResult> detail(String id, String source);

    /**
     * POST /api/v1/file/delete
     */
    ApiResponse<Void> delete(FileDeleteParam req);
}
