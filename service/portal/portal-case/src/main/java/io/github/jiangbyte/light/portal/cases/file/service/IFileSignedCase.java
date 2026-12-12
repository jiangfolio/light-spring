package io.github.jiangbyte.light.portal.cases.file.service;

import io.github.jiangbyte.light.types.response.ApiResponse;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

/**
 * 门户签名 URL 直通用例契约。
 */
public interface IFileSignedCase {

    /**
     * 签名 PUT：验签通过后写入对象（分片路径走分片写入逻辑）。
     */
    ApiResponse<Void> put(String key, String expires, String method, String sig, byte[] body);

    /**
     * 签名 GET：验签通过后流式返回对象内容。
     */
    ResponseEntity<Resource> get(String key, String expires, String method, String sig);
}
