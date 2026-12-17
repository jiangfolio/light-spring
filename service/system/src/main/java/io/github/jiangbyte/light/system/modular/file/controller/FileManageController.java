package io.github.jiangbyte.light.system.modular.file.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.file.param.FileDeleteParam;
import io.github.jiangbyte.light.system.modular.file.param.FileDetailParam;
import io.github.jiangbyte.light.system.modular.file.param.FilePageParam;
import io.github.jiangbyte.light.system.modular.file.result.FileResult;
import io.github.jiangbyte.light.system.modular.file.service.FileManageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端文件元数据接口：page / detail / delete。
 */
@RestController
@RequestMapping("/api/v1/file")
@RequiredArgsConstructor
public class FileManageController {

    private final FileManageService fileManageService;

    /**
     * GET /api/v1/file/page
     */
    @SaCheckPermission(value = Perm.SYSTEM_FILE_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<Page<FileResult>> page(
            @Valid FilePageParam query, Page<FileResult> page) {
        return ApiResponse.ok(fileManageService.page(page, query));
    }

    /**
     * GET /api/v1/file/detail
     */
    @SaCheckPermission(value = Perm.SYSTEM_FILE_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<FileResult> detail(@Valid FileDetailParam query) {
        return ApiResponse.ok(fileManageService.detail(query));
    }

    /**
     * POST /api/v1/file/delete
     */
    @SaCheckPermission(value = Perm.SYSTEM_FILE_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid FileDeleteParam req) {
        fileManageService.delete(req);
        return ApiResponse.ok();
    }
}
