package io.github.jiangbyte.light.system.api.file;

import io.github.jiangbyte.light.system.api.file.param.FileDownloadUrlParam;
import io.github.jiangbyte.light.system.api.file.param.FileKeyParam;
import io.github.jiangbyte.light.system.api.file.param.FileSignedParam;
import io.github.jiangbyte.light.system.api.file.result.FileDownloadUrlResult;
import io.github.jiangbyte.light.shared.core.response.Result;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

/**
 * 文件下载 HTTP 契约。
 */
public interface IFileDownloadApi {

    /**
     * GET /api/v1/file/download：需有效签名查询参数；无签名 / 验签失败返回 403。
     */
    ResponseEntity<Resource> download(FileSignedParam query);

    /**
     * GET /api/v1/file/download/url：生成下载地址（需权限）。
     */
    Result<FileDownloadUrlResult> downloadUrl(FileDownloadUrlParam query);

    /**
     * GET /api/v1/file/public：仅全局 public 模式可匿名访问；private → 403。
     */
    ResponseEntity<Resource> publicFile(FileKeyParam query);
}
