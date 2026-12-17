package io.github.jiangbyte.light.system.modular.config.param;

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
public class SecurityConfigPageParam {
    private Long page;
    private Long page_size;
    private String config_key;
    private Integer status;
}
