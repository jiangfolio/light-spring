package io.github.jiangbyte.light.system.modular.config.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 通用配置分页查询（group_name 仅允许 storage 等非安全分组）。
 */
@Data
@Schema(description = "通用配置分页查询（group_name 仅允许 storage 等非安全分组）")
public class ConfigPageParam {
    @Schema(description = "groupName")
    private String groupName;
    @Schema(description = "configKey")
    private String configKey;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
}
