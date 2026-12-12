package io.github.jiangbyte.light.system.api.file;

import io.github.jiangbyte.light.system.api.file.dto.FileDeleteReq;
import io.github.jiangbyte.light.system.api.file.dto.FileInfo;
import io.github.jiangbyte.light.system.api.file.dto.FilePageResp;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 管理端文件元数据 HTTP 契约：page / detail / delete。
 */
public interface IFileManageApi {

    /**
     * GET /api/v1/file/page
     */
    ApiResponse<FilePageResp> page(
            String page,
            String pageSize,
            String source,
            String originalName,
            String objectKey,
            String bizType);

    /**
     * GET /api/v1/file/detail
     */
    ApiResponse<FileInfo> detail(String id, String source);

    /**
     * POST /api/v1/file/delete
     */
    ApiResponse<Void> delete(FileDeleteReq req);
}
