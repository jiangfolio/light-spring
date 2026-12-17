package io.github.jiangbyte.light.system.trigger.http.file;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.api.file.IFileManageApi;
import io.github.jiangbyte.light.system.api.file.param.FileDeleteParam;
import io.github.jiangbyte.light.system.api.file.result.FileResult;
import io.github.jiangbyte.light.system.api.file.result.FilePageResult;
import io.github.jiangbyte.light.system.cases.file.service.IFileManageCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端文件元数据接口：page / detail / delete。
 */
@RestController
@RequestMapping("/api/v1/file")
@RequiredArgsConstructor
public class FileManageController implements IFileManageApi {

    private final IFileManageCase fileManageCase;

    /**
     * GET /api/v1/file/page
     */
    @SaCheckPermission(value = Perm.SYSTEM_FILE_PAGE, type = "system")
    @Override
    @GetMapping("/page")
    public ApiResponse<FilePageResult> page(
            @RequestParam(name = "page") Long page,
            @RequestParam(name = "page_size") Long pageSize,
            @RequestParam(name = "source", required = false) String source,
            @RequestParam(name = "original_name", required = false) String originalName,
            @RequestParam(name = "object_key", required = false) String objectKey,
            @RequestParam(name = "biz_type", required = false) String bizType) {
        return ApiResponse.ok(
                fileManageCase.page(page, pageSize, source, originalName, objectKey, bizType));
    }

    /**
     * GET /api/v1/file/detail
     */
    @SaCheckPermission(value = Perm.SYSTEM_FILE_DETAIL, type = "system")
    @Override
    @GetMapping("/detail")
    public ApiResponse<FileResult> detail(
            @RequestParam(name = "id") String id, @RequestParam(name = "source") String source) {
        return ApiResponse.ok(fileManageCase.detail(id, source));
    }

    /**
     * POST /api/v1/file/delete
     */
    @SaCheckPermission(value = Perm.SYSTEM_FILE_DELETE, type = "system")
    @Override
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody FileDeleteParam req) {
        fileManageCase.delete(req);
        return ApiResponse.ok();
    }
}
