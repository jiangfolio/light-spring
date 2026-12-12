package io.github.jiangbyte.light.infrastructure.cache.appcfg;

import java.util.List;

/**
 * 从持久化装载启用中的 sys_config。
 */
@FunctionalInterface
public interface AppConfigLoader {

    /**
     * 列出 status=1 的配置项。
     */
    List<AppConfigItem> listEnabled();
}
