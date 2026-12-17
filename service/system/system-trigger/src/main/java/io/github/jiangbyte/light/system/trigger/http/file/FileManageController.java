package io.github.jiangbyte.light.system.trigger.http.file;

import io.github.jiangbyte.light.types.auth.LoginTypes;
import io.github.jiangbyte.light.infrastructure.security.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.types.perm.Perm;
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

/**
 * 管理端文件元数据接口：page / detail / delete。
 */
@RestController
@RequestMapping("/api/v1/file")
@RequiredArgsConstructor
@AuditLog(module = "文件")
public class FileManageController implements IFileManageApi {

    private final IFileManageCase fileManageCase;

    /**
     * GET /api/v1/file/page
     */
    @SaCheckPermission(value = Perm.SYSTEM_FILE_PAGE, type = LoginTypes.SYSTEM)
    @Override
    @AuditLog(
            module = "文件",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "文件：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "文件：分页查询失败：#{#safeError}")
    @GetMapping("/page")
    public ApiResponse<Page<FileResult>> page(
            Page<FileResult> page,
            @RequestParam(name = "source", required = false) String source,
            @RequestParam(name = "original_name", required = false) String originalName,
            @RequestParam(name = "object_key", required = false) String objectKey,
            @RequestParam(name = "biz_type", required = false) String bizType) {
        return ApiResponse.ok(
                fileManageCase.page(page, source, originalName, objectKey, bizType));
    }

    /**
     * GET /api/v1/file/detail
     */
    @SaCheckPermission(value = Perm.SYSTEM_FILE_DETAIL, type = LoginTypes.SYSTEM)
    @Override
    @AuditLog(
            module = "文件",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "文件：查询详情",
            failSummary = "文件：查询详情失败：#{#safeError}")
    @GetMapping("/detail")
    public ApiResponse<FileResult> detail(
            @RequestParam(name = "id") String id, @RequestParam(name = "source") String source) {
        return ApiResponse.ok(fileManageCase.detail(id, source));
    }

    /**
     * POST /api/v1/file/delete
     */
    @SaCheckPermission(value = Perm.SYSTEM_FILE_DELETE, type = LoginTypes.SYSTEM)
    @Override
    @AuditLog(
            module = "文件",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "文件：删除失败：#{#safeError}")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody FileDeleteParam req) {
        fileManageCase.delete(req);
        return ApiResponse.ok();
    }
}
