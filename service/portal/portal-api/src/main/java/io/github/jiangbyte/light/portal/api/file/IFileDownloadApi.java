package io.github.jiangbyte.light.portal.api.file;

import io.github.jiangbyte.light.portal.api.file.result.FileDownloadUrlResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

/**
 * 门户文件下载 HTTP 契约：签名下载 / 限时 URL / 公开对象。
 */
public interface IFileDownloadApi {

    /**
     * 签名下载（无签名 / 验签失败返回 403）。
     */
    ResponseEntity<Resource> download(String key, String expires, String method, String sig);

    /**
     * 获取限时签名下载 URL（需登录）。
     */
    ApiResponse<FileDownloadUrlResult> downloadUrl(String id);

    /**
     * 仅公开对象可匿名访问；私有对象 403。
     */
    ResponseEntity<Resource> publicFile(String key);
}
