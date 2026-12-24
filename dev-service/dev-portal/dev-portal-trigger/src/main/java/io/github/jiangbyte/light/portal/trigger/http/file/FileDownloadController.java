package io.github.jiangbyte.light.portal.trigger.http.file;

import io.github.jiangbyte.light.shared.core.LoginTypes;
import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.portal.api.file.IFileDownloadApi;
import io.github.jiangbyte.light.portal.api.file.result.FileDownloadUrlResult;
import io.github.jiangbyte.light.portal.cases.file.service.IFileDownloadCase;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

/**
 * 门户文件下载接口：文件流响应不走统一 JSON 包络。
 */
@Tag(name = "门户文件下载接口：文件流响应不走统一 JSON 包络")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@AuditLog(module = "文件")
public class FileDownloadController implements IFileDownloadApi {

    private final IFileDownloadCase fileDownloadCase;

    /**
     * GET /api/v1/file/download：需有效签名查询参数；无签名 / 验签失败返回 403。
     */
    @Override
    @SaIgnore
    @AuditLog(
            module = "文件",
            name = "download",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "文件：download",
            failSummary = "文件：download失败：#{#safeError}")
    @Operation(summary = "需有效签名查询参数；无签名 / 验签失败返回 403")
    @GetMapping("/file/download")
    public ResponseEntity<Resource> download(
            @Parameter(description = "对象键") @RequestParam(name = "key") String key,
            @Parameter(description = "过期时间") @RequestParam(name = "expires", required = false) String expires,
            @Parameter(description = "HTTP 方法") @RequestParam(name = "method", required = false) String method,
            @Parameter(description = "签名") @RequestParam(name = "sig", required = false) String sig) {
        return fileDownloadCase.streamWithSignature(key, expires, method, sig, true);
    }

    /**
     * GET /api/v1/file/download/url：获取限时签名下载 URL（需登录）。
     */
    @Override
    @SaCheckLogin(type = LoginTypes.PORTAL)
    @AuditLog(
            module = "文件",
            name = "downloadUrl",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "文件：downloadUrl",
            failSummary = "文件：downloadUrl失败：#{#safeError}")
    @Operation(summary = "获取限时签名下载 URL（需登录）")
    @GetMapping("/file/download/url")
    public Result<FileDownloadUrlResult> downloadUrl(@Parameter(description = "主键；JSON 为数字字符串") @RequestParam(name = "id") String id) {
        return Result.success(fileDownloadCase.downloadUrl(id));
    }

    /**
     * GET /api/v1/file/public：仅公开对象可匿名访问；私有对象 403。
     */
    @Override
    @SaIgnore
    @AuditLog(
            module = "文件",
            name = "publicFile",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "文件：publicFile",
            failSummary = "文件：publicFile失败：#{#safeError}")
    @Operation(summary = "仅公开对象可匿名访问；私有对象 403")
    @GetMapping("/file/public")
    public ResponseEntity<Resource> publicFile(@Parameter(description = "对象键") @RequestParam(name = "key") String key) {
        return fileDownloadCase.streamPublic(key);
    }
}
