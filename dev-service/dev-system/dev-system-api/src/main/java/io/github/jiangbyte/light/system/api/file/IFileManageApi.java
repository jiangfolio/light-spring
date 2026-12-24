package io.github.jiangbyte.light.system.api.file;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import io.github.jiangbyte.light.system.api.file.param.FileDeleteParam;
import io.github.jiangbyte.light.system.api.file.param.FileDetailParam;
import io.github.jiangbyte.light.system.api.file.param.FilePageParam;
import io.github.jiangbyte.light.system.api.file.result.FileResult;
import io.github.jiangbyte.light.shared.core.response.Result;

/**
 * 管理端文件元数据 HTTP 契约：page / detail / delete。
 */
public interface IFileManageApi {

    /**
     * GET /api/v1/file/page
     */
    Result<Page<FileResult>> page(Page<FileResult> page, FilePageParam query);

    /**
     * GET /api/v1/file/detail
     */
    Result<FileResult> detail(FileDetailParam query);

    /**
     * POST /api/v1/file/delete
     */
    Result<Void> delete(FileDeleteParam req);
}
