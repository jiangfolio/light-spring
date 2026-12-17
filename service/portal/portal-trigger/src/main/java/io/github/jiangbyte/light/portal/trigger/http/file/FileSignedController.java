package io.github.jiangbyte.light.portal.trigger.http.file;

import io.github.jiangbyte.light.infrastructure.security.audit.AuditLog;

import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.portal.api.file.IFileSignedApi;
import io.github.jiangbyte.light.portal.cases.file.service.IFileSignedCase;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 签名 URL 直通接口（承接 LocalObjectStorage.signUrl 生成的地址，凭 HMAC 签名访问，无需登录态）。
 */
@SaIgnore
@RestController
@RequestMapping("/api/v1/file/signed")
@RequiredArgsConstructor
@AuditLog(module = "文件")
public class FileSignedController implements IFileSignedApi {

    private final IFileSignedCase fileSignedCase;

    /**
     * PUT /api/v1/file/signed：签名上传（分片或通用对象）。
     */
    @Override
    @AuditLog(
            module = "文件",
            name = "put",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "文件：put",
            failSummary = "文件：put失败：#{#safeError}")
    @PutMapping
    public ApiResponse<Void> put(
            @RequestParam(name = "key") String key,
            @RequestParam(name = "expires") String expires,
            @RequestParam(name = "method") String method,
            @RequestParam(name = "sig") String sig,
            @RequestBody byte[] body) {
        return fileSignedCase.put(key, expires, method, sig, body);
    }

    /**
     * GET /api/v1/file/signed：签名下载。
     */
    @Override
    @AuditLog(
            module = "文件",
            name = "get",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "文件：get",
            failSummary = "文件：get失败：#{#safeError}")
    @GetMapping
    public ResponseEntity<Resource> get(
            @RequestParam(name = "key") String key,
            @RequestParam(name = "expires") String expires,
            @RequestParam(name = "method") String method,
            @RequestParam(name = "sig") String sig) {
        return fileSignedCase.get(key, expires, method, sig);
    }
}
