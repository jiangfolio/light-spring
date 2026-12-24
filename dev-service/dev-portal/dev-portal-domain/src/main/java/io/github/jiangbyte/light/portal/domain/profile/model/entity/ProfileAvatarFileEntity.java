package io.github.jiangbyte.light.portal.domain.profile.model.entity;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 头像文件元数据领域实体（biz_file 的子集）。
 */
@Data
@Schema(description = "头像文件元数据领域实体（biz_file 的子集）")
public class ProfileAvatarFileEntity {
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
