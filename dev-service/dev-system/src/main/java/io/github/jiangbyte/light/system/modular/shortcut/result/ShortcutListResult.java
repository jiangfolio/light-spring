package io.github.jiangbyte.light.system.modular.shortcut.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 快捷入口列表响应。
 */
@Data
@Schema(description = "快捷入口列表响应")
public class ShortcutListResult {
    @Schema(description = "列表数据")
    private List<ShortcutResult> items;
}
