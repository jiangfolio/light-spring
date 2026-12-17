package io.github.jiangbyte.light.system.modular.config.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 配置更新单元（按 config_key 定位）。
 */
@Data
public class ConfigUpdateItemParam {
    @NotBlank(message = "config_key 不能为空")
    private String configKey;

    @NotNull(message = "config_value 不能为空")
    private String configValue;
}
