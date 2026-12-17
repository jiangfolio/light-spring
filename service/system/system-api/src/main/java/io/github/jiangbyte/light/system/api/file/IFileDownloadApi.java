package io.github.jiangbyte.light.system.api.file;

import io.github.jiangbyte.light.system.api.file.result.FileDownloadUrlResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

/**
 * 文件下载 HTTP 契约。
 */
public interface IFileDownloadApi {

    /**
     * GET /api/v1/file/download：需有效签名查询参数；无签名 / 验签失败返回 403。
     */
    ResponseEntity<Resource> download(
            String key, String expires, String method, String sig);

    /**
     * GET /api/v1/file/download/url：生成下载地址（需权限）。
     */
    ApiResponse<FileDownloadUrlResult> downloadUrl(String id, String source);

    /**
     * GET /api/v1/file/public：仅全局 public 模式可匿名访问；private → 403。
     */
    ResponseEntity<Resource> publicFile(String key);
}
