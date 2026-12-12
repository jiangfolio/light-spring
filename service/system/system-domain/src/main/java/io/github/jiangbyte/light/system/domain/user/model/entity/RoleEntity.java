package io.github.jiangbyte.light.system.domain.user.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 角色只读视图（用户上下文做角色存在性与权限校验时使用）。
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
