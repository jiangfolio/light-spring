package io.github.jiangbyte.light.portal.modular.file.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.portal.modular.file.result.FileDownloadUrlResult;
import io.github.jiangbyte.light.portal.modular.file.service.FileDownloadService;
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
public class FileDownloadController {

    private final FileDownloadService fileDownloadService;

    /**
     * GET /api/v1/file/download：需有效签名查询参数；无签名 / 验签失败返回 403（对齐 gozero）。
     */
    @SaIgnore
    @GetMapping("/file/download")
    public ResponseEntity<Resource> download(
            @RequestParam(name = "key") String key,
            @RequestParam(name = "expires", required = false) String expires,
            @RequestParam(name = "method", required = false) String method,
            @RequestParam(name = "sig", required = false) String sig) {
        return fileDownloadService.streamWithSignature(key, expires, method, sig, true);
    }

    /**
     * GET /api/v1/file/download/url：获取限时签名下载 URL（需登录）。
     */
    @SaCheckLogin(type = "portal")
    @GetMapping("/file/download/url")
    public ApiResponse<FileDownloadUrlResult> downloadUrl(@RequestParam(name = "id") Long id) {
        return ApiResponse.ok(fileDownloadService.downloadUrl(id));
    }

    /**
     * GET /api/v1/file/public：仅公开对象可匿名访问；私有对象 403。
     */
    @SaIgnore
    @GetMapping("/file/public")
    public ResponseEntity<Resource> publicFile(@RequestParam(name = "key") String key) {
        return fileDownloadService.streamPublic(key);
    }
}
