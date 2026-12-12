package io.github.jiangbyte.light.system.domain.user.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 用户-角色关联领域实体（无持久化注解）。
 */
@Data
public class UserRoleRelEntity {
    private Long id;
    private Long userId;
    private Long roleId;
    private Long createdBy;
    private LocalDateTime createdAt;
}
