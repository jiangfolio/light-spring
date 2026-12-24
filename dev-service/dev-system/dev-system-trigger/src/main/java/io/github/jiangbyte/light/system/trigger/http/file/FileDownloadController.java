package io.github.jiangbyte.light.system.trigger.http.file;

import io.github.jiangbyte.light.shared.core.LoginTypes;
import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.system.api.file.IFileDownloadApi;
import io.github.jiangbyte.light.system.api.file.result.FileDownloadUrlResult;
import io.github.jiangbyte.light.system.cases.file.service.IFileDownloadCase;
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
 * 文件下载接口（二进制流 + 签名 URL）。
 */
@Tag(name = "文件下载接口（二进制流 + 签名 URL）")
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
     * GET /api/v1/file/download/url：生成下载地址（需权限）。
     */
    @Override
    @SaCheckPermission(value = "system:file:download_url", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "文件",
            name = "downloadUrl",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "文件：downloadUrl",
            failSummary = "文件：downloadUrl失败：#{#safeError}")
    @Operation(summary = "生成下载地址（需权限）")
    @GetMapping("/file/download/url")
    public Result<FileDownloadUrlResult> downloadUrl(
            @Parameter(description = "主键") @RequestParam(name = "id") String id, @Parameter(description = "来源") @RequestParam(name = "source") String source) {
        return Result.success(fileDownloadCase.downloadUrl(id, source));
    }

    /**
     * GET /api/v1/file/public：仅全局 public 模式可匿名访问；private → 403。
     */
    @Override
    @AuditLog(
            module = "文件",
            name = "publicFile",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "文件：publicFile",
            failSummary = "文件：publicFile失败：#{#safeError}")
    @Operation(summary = "仅全局 public 模式可匿名访问；private → 403")
    @GetMapping("/file/public")
    public ResponseEntity<Resource> publicFile(@Parameter(description = "对象键") @RequestParam(name = "key") String key) {
        return fileDownloadCase.streamPublic(key);
    }
}
