package io.github.jiangbyte.light.system.domain.shortcut.model.entity;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 用户工作台快捷入口领域实体（无持久化注解）。
 */
@Data
@Schema(description = "用户工作台快捷入口领域实体（无持久化注解）")
public class ShortcutEntity {
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "用户 ID；JSON 为数字字符串")
    private Long userId;
    @Schema(description = "resourceId；JSON 为数字字符串")
    private Long resourceId;
    @Schema(description = "sort；JSON 为数字字符串")
    private Integer sort;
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
