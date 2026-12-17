package io.github.jiangbyte.light.portal.cases.file.service;

import io.github.jiangbyte.light.portal.api.file.result.FileDownloadUrlResult;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

/**
 * 门户文件流式下载用例契约。
 */
public interface IFileDownloadCase {

    /**
     * 签名下载：缺签 / 验签失败 → 403；通过后按附件流返回。
     */
    ResponseEntity<Resource> streamWithSignature(
            String key, String expires, String method, String sig, boolean attachment);

    /**
     * 公开访问：非公开对象拒绝。
     */
    ResponseEntity<Resource> streamPublic(String key);

    /**
     * 流式返回对象内容。
     */
    ResponseEntity<Resource> stream(String key, boolean attachment);

    /**
     * 按文件记录 ID 生成限时签名下载 URL（仅记录归属人可取）。
     */
    FileDownloadUrlResult downloadUrl(String id);
}
