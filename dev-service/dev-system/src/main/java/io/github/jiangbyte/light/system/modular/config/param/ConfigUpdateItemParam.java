package io.github.jiangbyte.light.system.modular.config.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 配置更新单元（按 config_key 定位）。
 */
@Data
@Schema(description = "配置更新单元（按 config_key 定位）")
public class ConfigUpdateItemParam {
    @NotBlank(message = "config_key 不能为空")
    @Schema(description = "configKey")
    private String configKey;

    @NotNull(message = "config_value 不能为空")
    @Schema(description = "configValue")
    private String configValue;
}
