package io.github.jiangbyte.light.system.modular.shortcut.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 快捷入口更新入参。
 */
@Data
public class ShortcutUpdateReq {
    @NotBlank(message = "id 不能为空")
    private String id;

    private String resourceId;
    private String sort;
}
