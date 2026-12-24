package io.github.jiangbyte.light.system.modular.config.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 配置批量更新入参。
 */
@Data
@Schema(description = "配置批量更新入参")
public class ConfigUpdateParam {
    @NotEmpty(message = "缺少 items")
    @Schema(description = "列表数据")
    private List<ConfigUpdateItemParam> items;
}
