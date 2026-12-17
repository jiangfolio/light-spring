package io.github.jiangbyte.light.system.modular.file.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.file.result.FileDownloadUrlResult;
import io.github.jiangbyte.light.system.modular.file.service.FileDownloadService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 文件下载接口（二进制流 + 签名 URL）。
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class FileDownloadController {

    private final FileDownloadService fileDownloadService;

    /**
     * GET /api/v1/file/download：需有效签名查询参数；无签名 / 验签失败返回 403。
     */
    @GetMapping("/file/download")
    public ResponseEntity<Resource> download(
            @RequestParam(name = "key") String key,
            @RequestParam(name = "expires", required = false) String expires,
            @RequestParam(name = "method", required = false) String method,
            @RequestParam(name = "sig", required = false) String sig) {
        return fileDownloadService.streamWithSignature(key, expires, method, sig, true);
    }

    /**
     * GET /api/v1/file/download/url：生成下载地址（需权限）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_FILE_DOWNLOAD_URL, type = "system")
    @GetMapping("/file/download/url")
    public ApiResponse<FileDownloadUrlResult> downloadUrl(
            @RequestParam(name = "id") Long id, @RequestParam(name = "source") String source) {
        return ApiResponse.ok(fileDownloadService.downloadUrl(id, source));
    }

    /**
     * GET /api/v1/file/public：仅全局 public 模式可匿名访问；private → 403。
     */
    @GetMapping("/file/public")
    public ResponseEntity<Resource> publicFile(@RequestParam(name = "key") String key) {
        return fileDownloadService.streamPublic(key);
    }
}
