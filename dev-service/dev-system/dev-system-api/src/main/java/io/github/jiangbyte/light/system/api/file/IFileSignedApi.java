package io.github.jiangbyte.light.system.api.file;

import io.github.jiangbyte.light.system.api.file.param.FileSignedParam;
import io.github.jiangbyte.light.shared.core.response.Result;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

/**
 * 签名 URL 直通 HTTP 契约。
 */
public interface IFileSignedApi {

    /**
     * PUT /api/v1/file/signed：签名上传（分片或通用对象）。
     */
    Result<Void> put(FileSignedParam query, byte[] body);

    /**
     * GET /api/v1/file/signed：签名下载。
     */
    ResponseEntity<Resource> get(FileSignedParam query);
}
