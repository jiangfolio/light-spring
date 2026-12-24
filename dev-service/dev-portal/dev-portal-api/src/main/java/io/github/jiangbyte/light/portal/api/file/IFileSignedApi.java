package io.github.jiangbyte.light.portal.api.file;

import io.github.jiangbyte.light.portal.api.file.param.FileSignedParam;
import io.github.jiangbyte.light.shared.core.response.Result;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

/**
 * 门户签名 URL 直通 HTTP 契约（凭 HMAC 签名访问，无需登录态）。
 */
public interface IFileSignedApi {

    /**
     * 签名上传（分片或通用对象）。
     */
    Result<Void> put(FileSignedParam query, byte[] body);

    /**
     * 签名下载。
     */
    ResponseEntity<Resource> get(FileSignedParam query);
}
