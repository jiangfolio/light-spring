package io.github.jiangbyte.light.system.modular.config.result;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 配置行。
 */
@Data
public class ConfigResult {
    private Long id;
    private String configKey;
    private String configValue;
    private String valueType;
    private String groupName;
    private String remark;
    private Integer status;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
