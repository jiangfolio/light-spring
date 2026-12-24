package io.github.jiangbyte.light.portal.modular.file.result;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 直传分片响应。
 */
@Data
@Schema(description = "直传分片响应")
public class FilePutPartResult {

    /**
     * 分片号（数字字符串）
     */
    @Schema(description = "分片号（数字字符串）")
    private Long partNumber;

    /**
     * 分片大小（字节，数字字符串）
     */
    @Schema(description = "分片大小（字节，数字字符串）")
    private String size;

    /**
     * 分片内容 SHA-256
     */
    @Schema(description = "分片内容 SHA-256")
    private String sha256;
}
