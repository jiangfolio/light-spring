package io.github.jiangbyte.light.portal.api.file;

import io.github.jiangbyte.light.portal.api.file.param.FileKeyParam;
import io.github.jiangbyte.light.portal.api.file.param.FileSignedParam;
import io.github.jiangbyte.light.portal.api.file.result.FileDownloadUrlResult;
import io.github.jiangbyte.light.shared.core.response.IdParam;
import io.github.jiangbyte.light.shared.core.response.Result;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

/**
 * 门户文件下载 HTTP 契约：签名下载 / 限时 URL / 公开对象。
 */
public interface IFileDownloadApi {

    /**
     * 签名下载（无签名 / 验签失败返回 403）。
     */
    ResponseEntity<Resource> download(FileSignedParam query);

    /**
     * 获取限时签名下载 URL（需登录）。
     */
    Result<FileDownloadUrlResult> downloadUrl(IdParam query);

    /**
     * 仅公开对象可匿名访问；私有对象 403。
     */
    ResponseEntity<Resource> publicFile(FileKeyParam query);
}
