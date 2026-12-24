package io.github.jiangbyte.light.system.modular.shortcut.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 快捷入口更新入参。
 */
@Data
@Schema(description = "快捷入口更新入参")
public class ShortcutUpdateParam {
    @NotNull(message = "id 不能为空")
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    @Schema(description = "resourceId；JSON 为数字字符串")
    private Long resourceId;
    @Schema(description = "sort；JSON 为数字字符串")
    private Integer sort;
}
