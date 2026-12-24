package io.github.jiangbyte.light.system.trigger.http.file;

import io.github.jiangbyte.light.shared.core.LoginTypes;
import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.system.api.file.IFileManageApi;
import io.github.jiangbyte.light.system.api.file.param.FileDeleteParam;
import io.github.jiangbyte.light.system.api.file.result.FileResult;
import io.github.jiangbyte.light.system.cases.file.service.IFileManageCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.github.jiangbyte.light.shared.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

/**
 * 管理端文件元数据接口：page / detail / delete。
 */
@Tag(name = "管理端文件元数据接口：page / detail / delete")
@RestController
@RequestMapping("/api/v1/file")
@RequiredArgsConstructor
@AuditLog(module = "文件")
public class FileManageController implements IFileManageApi {

    private final IFileManageCase fileManageCase;

    /**
     * GET /api/v1/file/page
     */
    @SaCheckPermission(value = "system:file:page", type = LoginTypes.SYSTEM)
    @Override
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
            Page<FileResult> page,
            @Parameter(description = "来源") @RequestParam(name = "source", required = false) String source,
            @Parameter(description = "原始文件名") @RequestParam(name = "original_name", required = false) String originalName,
            @Parameter(description = "对象键") @RequestParam(name = "object_key", required = false) String objectKey,
            @Parameter(description = "业务类型") @RequestParam(name = "biz_type", required = false) String bizType) {
        return Result.success(
                fileManageCase.page(page, source, originalName, objectKey, bizType));
    }

    /**
     * GET /api/v1/file/detail
     */
    @SaCheckPermission(value = "system:file:detail", type = LoginTypes.SYSTEM)
    @Override
    @AuditLog(
            module = "文件",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "文件：查询详情",
            failSummary = "文件：查询详情失败：#{#safeError}")
    @Operation(summary = "查询详情")
    @GetMapping("/detail")
    public Result<FileResult> detail(
            @Parameter(description = "主键") @RequestParam(name = "id") String id, @Parameter(description = "来源") @RequestParam(name = "source") String source) {
        return Result.success(fileManageCase.detail(id, source));
    }

    /**
     * POST /api/v1/file/delete
     */
    @SaCheckPermission(value = "system:file:delete", type = LoginTypes.SYSTEM)
    @Override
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
    public Result<Void> delete(@RequestBody FileDeleteParam req) {
        fileManageCase.delete(req);
        return Result.success();
    }
}
