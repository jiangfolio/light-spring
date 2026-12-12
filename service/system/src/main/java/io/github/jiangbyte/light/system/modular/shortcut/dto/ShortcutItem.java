package io.github.jiangbyte.light.system.modular.shortcut.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 快捷入口行。
 */
@Data
public class ShortcutItem {
    private String id;
    private String resourceId;
    private String title;
    private String path;
    private String icon;
    private String sort;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
