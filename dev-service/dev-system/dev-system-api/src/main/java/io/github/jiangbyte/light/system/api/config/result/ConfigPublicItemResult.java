package io.github.jiangbyte.light.system.api.config.result;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 公开配置精简行。
 */
@Data
@Schema(description = "公开配置精简行")
public class ConfigPublicItemResult {
    @Schema(description = "configKey")
    private String configKey;
    @Schema(description = "configValue")
    private String configValue;
    @Schema(description = "valueType")
    private String valueType;
    @Schema(description = "groupName")
    private String groupName;
}
