package io.github.jiangbyte.light.system.modular.shortcut.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 快捷入口列表响应。
 */
@Data
public class ShortcutListResp {
    private List<ShortcutItem> items;
}
