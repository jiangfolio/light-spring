package io.github.jiangbyte.light.system.modular.config.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 配置批量更新入参。
 */
@Data
public class ConfigUpdateParam {
    @NotEmpty(message = "缺少 items")
    private List<ConfigUpdateItemParam> items;
}
