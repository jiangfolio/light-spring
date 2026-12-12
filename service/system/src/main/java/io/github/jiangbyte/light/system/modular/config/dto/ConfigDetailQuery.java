package io.github.jiangbyte.light.system.modular.config.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 配置详情查询（id / config_key 至少一个）。
 */
@Data
public class ConfigDetailQuery {
    private String id;
    private String config_key;
}
