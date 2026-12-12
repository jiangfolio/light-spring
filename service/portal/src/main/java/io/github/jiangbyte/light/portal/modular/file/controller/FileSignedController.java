package io.github.jiangbyte.light.portal.modular.file.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.portal.modular.file.service.FileSignedService;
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
public class FileSignedController {

    private final FileSignedService fileSignedService;

    /**
     * PUT /api/v1/file/signed：签名上传（分片或通用对象）。
     */
    @PutMapping
    public ApiResponse<Void> put(
            @RequestParam(name = "key") String key,
            @RequestParam(name = "expires") String expires,
            @RequestParam(name = "method") String method,
            @RequestParam(name = "sig") String sig,
            @RequestBody byte[] body) {
        return fileSignedService.put(key, expires, method, sig, body);
    }

    /**
     * GET /api/v1/file/signed：签名下载。
     */
    @GetMapping
    public ResponseEntity<Resource> get(
            @RequestParam(name = "key") String key,
            @RequestParam(name = "expires") String expires,
            @RequestParam(name = "method") String method,
            @RequestParam(name = "sig") String sig) {
        return fileSignedService.get(key, expires, method, sig);
    }
}
