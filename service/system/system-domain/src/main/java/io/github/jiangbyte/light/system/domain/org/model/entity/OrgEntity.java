package io.github.jiangbyte.light.system.domain.org.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 组织领域实体（无持久化注解）。
 */
@Data
public class OrgEntity {
    private Long id;
    private Long parentId;
    private String name;
    private String code;
    private Integer sort;
    private Integer status;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
