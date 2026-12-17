package io.github.jiangbyte.light.system.api.config.result;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 公开配置精简行。
 */
@Data
public class ConfigPublicItemResult {
    private String configKey;
    private String configValue;
    private String valueType;
    private String groupName;
}
