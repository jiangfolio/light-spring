package io.github.jiangbyte.light.system.domain.shortcut.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 用户工作台快捷入口领域实体（无持久化注解）。
 */
@Data
public class ShortcutEntity {
    private Long id;
    private Long userId;
    private Long resourceId;
    private Integer sort;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
