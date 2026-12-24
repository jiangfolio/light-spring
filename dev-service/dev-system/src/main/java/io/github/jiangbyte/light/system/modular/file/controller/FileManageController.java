package io.github.jiangbyte.light.system.modular.file.controller;

import io.github.jiangbyte.light.common.core.LoginTypes;
import io.github.jiangbyte.light.common.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.core.response.Result;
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
import io.github.jiangbyte.light.common.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 管理端文件元数据接口：page / detail / delete。
 */
@Tag(name = "管理端文件元数据接口：page / detail / delete")
@RestController
@RequestMapping("/api/v1/file")
@RequiredArgsConstructor
@AuditLog(module = "文件")
public class FileManageController {

    private final FileManageService fileManageService;

    /**
     * GET /api/v1/file/page
     */
    @SaCheckPermission(value = "system:file:page", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "文件",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "文件：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "文件：分页查询失败：#{#safeError}")
    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public Result<Page<FileResult>> page(
            @Valid FilePageParam query, Page<FileResult> page) {
        return Result.success(fileManageService.page(page, query));
    }

    /**
     * GET /api/v1/file/detail
     */
    @SaCheckPermission(value = "system:file:detail", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "文件",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "文件：查询详情",
            failSummary = "文件：查询详情失败：#{#safeError}")
    @Operation(summary = "查询详情")
    @GetMapping("/detail")
    public Result<FileResult> detail(@Valid FileDetailParam query) {
        return Result.success(fileManageService.detail(query));
    }

    /**
     * POST /api/v1/file/delete
     */
    @SaCheckPermission(value = "system:file:delete", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "文件",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "文件：删除失败：#{#safeError}")
    @Operation(summary = "删除")
    @NoRepeat
    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody @Valid FileDeleteParam req) {
        fileManageService.delete(req);
        return Result.success();
    }
}
