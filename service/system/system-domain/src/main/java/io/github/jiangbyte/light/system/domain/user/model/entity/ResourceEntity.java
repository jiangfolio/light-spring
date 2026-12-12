package io.github.jiangbyte.light.system.domain.user.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 资源只读视图（用户上下文组装资源树与权限码时使用）。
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
