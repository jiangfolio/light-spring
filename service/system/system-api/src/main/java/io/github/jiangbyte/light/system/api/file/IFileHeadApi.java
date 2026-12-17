package io.github.jiangbyte.light.system.api.file;

import io.github.jiangbyte.light.system.api.file.result.FileHeadResult;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 文件元信息 HTTP 契约。
 */
public interface IFileHeadApi {

    /**
     * GET /api/v1/file/head：查询文件元信息。
     */
    ApiResponse<FileHeadResult> head(String key);
}
