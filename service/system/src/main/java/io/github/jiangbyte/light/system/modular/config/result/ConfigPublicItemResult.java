package io.github.jiangbyte.light.system.modular.config.result;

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
