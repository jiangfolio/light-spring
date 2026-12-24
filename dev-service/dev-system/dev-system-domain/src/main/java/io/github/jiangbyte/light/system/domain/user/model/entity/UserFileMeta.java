package io.github.jiangbyte.light.system.domain.user.model.entity;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 用户侧文件元数据只读视图（用于头像归属/类型校验）。
 */
@Data
@Schema(description = "用户侧文件元数据只读视图（用于头像归属/类型校验）")
public class UserFileMeta {
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "objectKey")
    private String objectKey;
    @Schema(description = "originalName")
    private String originalName;
    @Schema(description = "contentType")
    private String contentType;
    @Schema(description = "bizType")
    private String bizType;
    @Schema(description = "创建人；JSON 为数字字符串")
    private Long createdBy;
}
