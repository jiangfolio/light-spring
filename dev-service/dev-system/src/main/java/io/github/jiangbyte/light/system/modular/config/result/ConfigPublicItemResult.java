package io.github.jiangbyte.light.system.modular.config.result;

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
