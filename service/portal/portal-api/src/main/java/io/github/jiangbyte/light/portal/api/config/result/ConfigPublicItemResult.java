package io.github.jiangbyte.light.portal.api.config.result;

import lombok.Data;

/**
 * 公开配置条目。
 */
@Data
public class ConfigPublicItemResult {

    /**
     * 配置键
     */
    private String configKey;

    /**
     * 配置值（原样字符串）
     */
    private String configValue;
}
