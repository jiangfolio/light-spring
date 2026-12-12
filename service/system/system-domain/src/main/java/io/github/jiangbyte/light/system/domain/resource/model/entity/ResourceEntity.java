package io.github.jiangbyte.light.system.domain.resource.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 资源领域实体（目录 / 菜单 / 按钮，无持久化注解）。
 */
@Data
public class ResourceEntity {
    private Long id;
    private Long parentId;
    private String name;
    private String type;
    private String permCode;
    private String path;
    private String componentPath;
    private String redirect;
    private String routeName;
    private String icon;
    private Integer hidden;
    private Integer keepAlive;
    private Integer affix;
    private Integer sort;
    private Integer status;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
