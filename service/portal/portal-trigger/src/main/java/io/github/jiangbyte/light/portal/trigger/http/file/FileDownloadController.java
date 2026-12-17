package io.github.jiangbyte.light.portal.trigger.http.file;

import io.github.jiangbyte.light.types.auth.LoginTypes;
import io.github.jiangbyte.light.infrastructure.security.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.types.response.ApiResponse;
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

/**
 * 门户文件下载接口：文件流响应不走统一 JSON 包络。
 */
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
    @GetMapping("/file/download")
    public ResponseEntity<Resource> download(
            @RequestParam(name = "key") String key,
            @RequestParam(name = "expires", required = false) String expires,
            @RequestParam(name = "method", required = false) String method,
            @RequestParam(name = "sig", required = false) String sig) {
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
    @GetMapping("/file/download/url")
    public ApiResponse<FileDownloadUrlResult> downloadUrl(@RequestParam(name = "id") String id) {
        return ApiResponse.ok(fileDownloadCase.downloadUrl(id));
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
    @GetMapping("/file/public")
    public ResponseEntity<Resource> publicFile(@RequestParam(name = "key") String key) {
        return fileDownloadCase.streamPublic(key);
    }
}
