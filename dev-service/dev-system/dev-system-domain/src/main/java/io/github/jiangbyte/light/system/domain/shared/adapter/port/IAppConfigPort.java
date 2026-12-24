package io.github.jiangbyte.light.system.domain.shared.adapter.port;

import java.util.Collection;
import java.util.Map;

/**
 * 动态配置读取端口（sys_config 热更新）。
 */
public interface IAppConfigPort {

    String getString(String key, String def);

    int getInt(String key, int def);

    boolean getBool(String key, boolean def);

    /** 配置写路径后推进代际，使读侧立刻回源。 */
    void invalidate();

    /** 按键集合批量读取启用中的配置（按 key 索引）。 */
    Map<String, ConfigView> listByKeys(Collection<String> keys);

    /** 配置只读视图（避免领域依赖缓存模块类型）。 */
    record ConfigView(
            String configKey,
            String configValue,
            String valueType,
            String groupName,
            Integer status) {}
}
