package io.github.jiangbyte.light.system.infrastructure.adapter.port.config;

import io.github.jiangbyte.light.infrastructure.cache.appcfg.AppConfigService;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAppConfigPort;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 动态配置读取端口实现：委托 Redis 代际缓存。
 */
@Component
@RequiredArgsConstructor
public class AppConfigPort implements IAppConfigPort {

    private final AppConfigService appConfigService;

    @Override
    public String getString(String key, String def) {
        return appConfigService.getString(key, def);
    }

    @Override
    public int getInt(String key, int def) {
        return appConfigService.getInt(key, def);
    }

    @Override
    public boolean getBool(String key, boolean def) {
        return appConfigService.getBool(key, def);
    }

    @Override
    public void invalidate() {
        appConfigService.invalidate();
    }

    @Override
    public Map<String, ConfigView> listByKeys(Collection<String> keys) {
        return appConfigService.listByKeys(keys).entrySet().stream()
                .collect(
                        Collectors.toMap(
                                Map.Entry::getKey,
                                e ->
                                        new ConfigView(
                                                e.getValue().getConfigKey(),
                                                e.getValue().getConfigValue(),
                                                e.getValue().getValueType(),
                                                e.getValue().getGroupName(),
                                                e.getValue().getStatus())));
    }
}
