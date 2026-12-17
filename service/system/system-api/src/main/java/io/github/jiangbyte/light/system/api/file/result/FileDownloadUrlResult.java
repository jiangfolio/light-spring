package io.github.jiangbyte.light.system.api.file.result;

import lombok.Data;

/**
 * 限时下载 URL 响应。
 */
@Data
public class FileDownloadUrlResult {

    private String downloadUrl;
    private String expiresAt;
}
