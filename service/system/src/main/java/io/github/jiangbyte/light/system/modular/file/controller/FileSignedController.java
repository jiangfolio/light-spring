package io.github.jiangbyte.light.system.modular.file.controller;

import io.github.jiangbyte.light.common.audit.AuditLog;

import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.modular.file.service.FileSignedService;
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
 * 签名 URL 直通接口（承接 LocalObjectStorage.signUrl 生成的地址）。
 */
@RestController
@RequestMapping("/api/v1/file/signed")
@RequiredArgsConstructor
@AuditLog(module = "文件")
public class FileSignedController {

    private final FileSignedService fileSignedService;

    /**
     * PUT /api/v1/file/signed：签名上传（分片或通用对象）。
     */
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
            @RequestParam(name = "expires", required = false) String expires,
            @RequestParam(name = "method", required = false) String method,
            @RequestParam(name = "sig", required = false) String sig,
            @RequestBody(required = false) byte[] body) {
        return fileSignedService.put(key, expires, method, sig, body);
    }

    /**
     * GET /api/v1/file/signed：签名下载。
     */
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
            @RequestParam(name = "expires", required = false) String expires,
            @RequestParam(name = "method", required = false) String method,
            @RequestParam(name = "sig", required = false) String sig) {
        return fileSignedService.get(key, expires, method, sig);
    }
}
