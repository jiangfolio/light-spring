package io.github.jiangbyte.light.portal.modular.file.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 获取分片上传 URL 入参。
 */
@Data
@Schema(description = "获取分片上传 URL 入参")
public class FileUploadPartUrlParam {

    /**
     * 目标对象存储键
     */
    @Schema(description = "目标对象存储键")
    private String objectKey;

    /**
     * 上传会话 ID
     */
    @Schema(description = "上传会话 ID")
    private String uploadId;

    /**
     * 分片号（数字字符串）
     */
    @Schema(description = "分片号（数字字符串）")
    private Long partNumber;

    /**
     * 本分片预期大小（字节，数字字符串，可空）
     */
    @Schema(description = "本分片预期大小（字节，数字字符串，可空）")
    private String size;

    /**
     * 本分片预期 SHA-256（可空，预留校验字段）
     */
    @Schema(description = "本分片预期 SHA-256（可空，预留校验字段）")
    private String chunkSha256;
}
