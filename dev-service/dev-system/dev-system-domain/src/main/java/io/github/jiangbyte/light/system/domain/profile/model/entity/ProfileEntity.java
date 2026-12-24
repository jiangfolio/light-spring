package io.github.jiangbyte.light.system.domain.profile.model.entity;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 个人中心领域实体（无持久化注解）。
 *
 * <p>profile 上下文自有读模型：基于用户数据，额外携带组织名，避免直接依赖其他上下文的实体。
 */
@Data
@Schema(description = "个人中心领域实体（无持久化注解）")
public class ProfileEntity {
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "组织 ID；JSON 为数字字符串")
    private Long orgId;
    @Schema(description = "orgName")
    private String orgName;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "密码哈希", hidden = true)
    private String passwordHash;
    @Schema(description = "昵称")
    private String nickname;
    @Schema(description = "头像")
    private String avatar;
    @Schema(description = "邮箱")
    private String email;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
    @Schema(description = "failCount；JSON 为数字字符串")
    private Integer failCount;
    @Schema(description = "lockedUntil")
    private LocalDateTime lockedUntil;
    @Schema(description = "passwordChangedAt")
    private LocalDateTime passwordChangedAt;
    @Schema(description = "mustChangePassword；JSON 为数字字符串")
    private Integer mustChangePassword;
    @Schema(description = "authVersion；JSON 为数字字符串")
    private Long authVersion;
    @Schema(description = "创建人；JSON 为数字字符串")
    private Long createdBy;
    @Schema(description = "更新人；JSON 为数字字符串")
    private Long updatedBy;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    /** 逻辑删除标记：0未删除 1已删除。当前未启用逻辑删除，删除仍为物理删除。 */
    @Schema(description = "逻辑删除标记：0未删除 1已删除；JSON 为数字字符串")
    private Integer deleted;
}
