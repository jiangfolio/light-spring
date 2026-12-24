package io.github.jiangbyte.light.system.domain.user.model.entity;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 用户-角色关联领域实体（无持久化注解）。
 */
@Data
@Schema(description = "用户-角色关联领域实体（无持久化注解）")
public class UserRoleRelEntity {
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "用户 ID；JSON 为数字字符串")
    private Long userId;
    @Schema(description = "角色 ID；JSON 为数字字符串")
    private Long roleId;
    @Schema(description = "创建人；JSON 为数字字符串")
    private Long createdBy;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
