package io.github.jiangbyte.light.system.modular.file.result;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 文件元数据出参（管理端列表/详情）。
 */
@Data
@Schema(description = "文件元数据出参（管理端列表/详情）")
public class FileResult {

    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "source")
    private String source;
    @Schema(description = "objectKey")
    private String objectKey;
    @Schema(description = "originalName")
    private String originalName;
    @Schema(description = "contentType")
    private String contentType;
    @Schema(description = "sizeBytes；JSON 为数字字符串")
    private Long sizeBytes;
    @Schema(description = "merkleSha256")
    private String merkleSha256;
    @Schema(description = "chunkCount；JSON 为数字字符串")
    private Integer chunkCount;
    @Schema(description = "provider")
    private String provider;
    @Schema(description = "accessMode")
    private String accessMode;
    @Schema(description = "bizType")
    private String bizType;
    @Schema(description = "bizId；JSON 为数字字符串")
    private Long bizId;
    @Schema(description = "url")
    private String url;
    @Schema(description = "创建人；JSON 为数字字符串")
    private Long createdBy;
    @Schema(description = "更新人；JSON 为数字字符串")
    private Long updatedBy;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
