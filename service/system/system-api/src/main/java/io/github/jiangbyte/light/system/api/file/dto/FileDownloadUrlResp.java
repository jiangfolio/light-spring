package io.github.jiangbyte.light.system.api.file.dto;

import lombok.Data;

/**
 * 限时下载 URL 响应。
 */
@Data
public class FileDownloadUrlResp {

    private String downloadUrl;
    private String expiresAt;
}
