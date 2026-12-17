package io.github.jiangbyte.light.portal.modular.file.result;

import lombok.Data;

/**
 * 获取下载 URL 响应。
 */
@Data
public class FileDownloadUrlResult {

    /**
     * 带签名的下载 URL（GET 方式，限时有效）
     */
    private String downloadUrl;

    /**
     * URL 过期时间（epoch 秒，数字字符串）
     */
    private String expiresAt;
}
