package io.github.jiangbyte.light.system.modular.config.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 安全配置分页查询。
 */
@Data
public class SecurityConfigPageQuery {
    private String page;
    private String page_size;
    private String config_key;
    private String status;
}
