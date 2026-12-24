package io.github.jiangbyte.light.system.modular.config.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 配置详情查询（id / config_key 至少一个）。
 */
@Data
@Schema(description = "配置详情查询（id / config_key 至少一个）")
public class ConfigDetailParam {
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "configKey")
    private String configKey;
}
