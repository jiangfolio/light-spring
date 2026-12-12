package io.github.jiangbyte.light.portal.api.file;

import io.github.jiangbyte.light.types.response.ApiResponse;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

/**
 * 门户签名 URL 直通 HTTP 契约（凭 HMAC 签名访问，无需登录态）。
 */
public interface IFileSignedApi {

    /**
     * 签名上传（分片或通用对象）。
     */
    ApiResponse<Void> put(String key, String expires, String method, String sig, byte[] body);

    /**
     * 签名下载。
     */
    ResponseEntity<Resource> get(String key, String expires, String method, String sig);
}
