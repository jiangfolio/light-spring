package io.github.jiangbyte.light.system.modular.file.result;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 已上传分片条目。
 */
@Data
@Schema(description = "已上传分片条目")
public class FileUploadPartResult {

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
