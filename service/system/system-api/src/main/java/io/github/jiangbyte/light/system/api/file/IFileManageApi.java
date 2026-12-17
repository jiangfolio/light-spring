package io.github.jiangbyte.light.system.api.file;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import io.github.jiangbyte.light.system.api.file.param.FileDeleteParam;
import io.github.jiangbyte.light.system.api.file.result.FileResult;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 管理端文件元数据 HTTP 契约：page / detail / delete。
 */
public interface IFileManageApi {

    /**
     * GET /api/v1/file/page
     */
    ApiResponse<Page<FileResult>> page(
            Page<FileResult> page,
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
