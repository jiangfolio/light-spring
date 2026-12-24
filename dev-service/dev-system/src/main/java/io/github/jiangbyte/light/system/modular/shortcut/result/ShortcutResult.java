package io.github.jiangbyte.light.system.modular.shortcut.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 快捷入口行。
 */
@Data
@Schema(description = "快捷入口行")
public class ShortcutResult {
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "resourceId；JSON 为数字字符串")
    private Long resourceId;
    @Schema(description = "title")
    private String title;
    @Schema(description = "path")
    private String path;
    @Schema(description = "icon")
    private String icon;
    @Schema(description = "sort；JSON 为数字字符串")
    private Integer sort;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
