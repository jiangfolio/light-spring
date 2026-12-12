package io.github.jiangbyte.light.infrastructure.cache.appcfg;

import lombok.Data;

/**
 * Redis 缓存中的单条启用配置（与 gozero appcfg.Item 对齐）。
 */
@Data
public class AppConfigItem {

    private String configKey;
    private String configValue;
    private String valueType;
    private String groupName;
    private Integer status;
}
