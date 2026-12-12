package io.github.jiangbyte.light.system.modular.config.dto;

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
public class ConfigItem {
    private String id;
    private String configKey;
    private String configValue;
    private String valueType;
    private String groupName;
    private String remark;
    private String status;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
