package io.github.jiangbyte.light.system.api.file;

import io.github.jiangbyte.light.types.response.ApiResponse;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

/**
 * 签名 URL 直通 HTTP 契约。
 */
public interface IFileSignedApi {

    /**
     * PUT /api/v1/file/signed：签名上传（分片或通用对象）。
     */
    ApiResponse<Void> put(String key, String expires, String method, String sig, byte[] body);

    /**
     * GET /api/v1/file/signed：签名下载。
     */
    ResponseEntity<Resource> get(String key, String expires, String method, String sig);
}
