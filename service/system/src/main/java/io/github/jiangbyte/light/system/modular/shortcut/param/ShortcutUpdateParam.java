package io.github.jiangbyte.light.system.modular.shortcut.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 快捷入口更新入参。
 */
@Data
public class ShortcutUpdateParam {
    @NotNull(message = "id 不能为空")
    private Long id;

    private Long resourceId;
    private Integer sort;
}
