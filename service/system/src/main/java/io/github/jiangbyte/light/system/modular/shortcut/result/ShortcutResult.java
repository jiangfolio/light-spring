package io.github.jiangbyte.light.system.modular.shortcut.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 快捷入口行。
 */
@Data
public class ShortcutResult {
    private Long id;
    private Long resourceId;
    private String title;
    private String path;
    private String icon;
    private Integer sort;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
