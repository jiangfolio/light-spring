package io.github.jiangbyte.light.system.cases.file.service;

import io.github.jiangbyte.light.system.api.file.result.FileDownloadUrlResult;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

/**
 * 文件下载用例契约。
 */
public interface IFileDownloadCase {

    /**
     * 按文件记录 ID 生成下载 URL：public 模式走公开直链，否则限时签名（S3 走预签名 GET）。
     */
    FileDownloadUrlResult downloadUrl(String id, String source);

    /**
     * 签名下载：缺签 / 验签失败 → 403。
     */
    ResponseEntity<Resource> streamWithSignature(
            String key, String expires, String method, String sig, boolean attachment);

    /**
     * 公开访问：全局 access_mode=public 才可匿名；private 模式一律 403。
     */
    ResponseEntity<Resource> streamPublic(String key);

    /**
     * 流式返回对象内容。
     */
    ResponseEntity<Resource> stream(String key, boolean attachment);
}
