package io.github.jiangbyte.light.portal.modular.config.dto;

import lombok.Data;

/**
 * 公开配置条目。
 */
@Data
public class ConfigPublicItem {

    /**
     * 配置键
     */
    private String configKey;

    /**
     * 配置值（原样字符串）
     */
    private String configValue;
}
