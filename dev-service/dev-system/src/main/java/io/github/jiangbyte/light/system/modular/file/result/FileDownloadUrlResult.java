package io.github.jiangbyte.light.system.modular.file.result;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 限时下载 URL 响应。
 */
@Data
@Schema(description = "限时下载 URL 响应")
public class FileDownloadUrlResult {

    @Schema(description = "downloadUrl")
    private String downloadUrl;
    @Schema(description = "expiresAt")
    private String expiresAt;
}
