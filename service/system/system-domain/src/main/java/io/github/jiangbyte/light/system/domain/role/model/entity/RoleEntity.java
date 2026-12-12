package io.github.jiangbyte.light.system.domain.role.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 系统角色领域实体（无持久化注解）。
 */
@Data
public class RoleEntity {
    private Long id;
    private String name;
    private String code;
    private Integer dataScope;
    private String remark;
    private Integer status;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
