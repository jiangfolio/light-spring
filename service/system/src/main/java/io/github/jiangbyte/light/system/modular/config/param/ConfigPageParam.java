package io.github.jiangbyte.light.system.modular.config.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 通用配置分页查询（group_name 仅允许 storage 等非安全分组）。
 */
@Data
public class ConfigPageParam {
    private Long page;
    private Long page_size;
    private String group_name;
    private String config_key;
    private Integer status;
}
