package io.github.jiangbyte.light.system.modular.file.result;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 文件元信息响应体。
 */
@Data
@Schema(description = "文件元信息响应体")
public class FileHeadResult {

    /**
     * 对象 key
     */
    @Schema(description = "对象 key")
    private String key;

    /**
     * 文件大小（字节，数字字符串）
     */
    @Schema(description = "文件大小（字节，数字字符串）")
    private String size;

    /**
     * 内容 Merkle SHA-256
     */
    @Schema(description = "内容 Merkle SHA-256")
    private String merkleSha256;

    /**
     * 分片数量（数字字符串）
     */
    @Schema(description = "分片数量（数字字符串）")
    private Integer chunkCount;

    /**
     * 公开访问 URL
     */
    @Schema(description = "公开访问 URL")
    private String publicUrl;
}
