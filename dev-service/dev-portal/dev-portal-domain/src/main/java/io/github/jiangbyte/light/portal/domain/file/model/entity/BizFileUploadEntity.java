package io.github.jiangbyte.light.portal.domain.file.model.entity;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 门户业务文件上传会话领域实体（无持久化注解）。
 */
@Data
@Schema(description = "门户业务文件上传会话领域实体（无持久化注解）")
public class BizFileUploadEntity {

    public static final int STATUS_UPLOADING = 0;
    public static final int STATUS_COMPLETED = 1;
    public static final int STATUS_ABORTED = 2;

    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "uploadId")
    private String uploadId;
    @Schema(description = "objectKey")
    private String objectKey;
    @Schema(description = "originalName")
    private String originalName;
    @Schema(description = "contentType")
    private String contentType;
    @Schema(description = "bizType")
    private String bizType;
    @Schema(description = "bizId；JSON 为数字字符串")
    private Long bizId;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
    @Schema(description = "expireAt")
    private LocalDateTime expireAt;
    @Schema(description = "创建人；JSON 为数字字符串")
    private Long createdBy;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    /** 逻辑删除标记：0未删除 1已删除。当前未启用逻辑删除，删除仍为物理删除。 */
    @Schema(description = "逻辑删除标记：0未删除 1已删除；JSON 为数字字符串")
    private Integer deleted;
}
