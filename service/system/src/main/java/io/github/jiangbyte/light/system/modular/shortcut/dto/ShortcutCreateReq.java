package io.github.jiangbyte.light.system.modular.shortcut.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 快捷入口创建入参。
 */
@Data
public class ShortcutCreateReq {
    @NotBlank(message = "resource_id 不能为空")
    private String resourceId;

    private String sort;
}
