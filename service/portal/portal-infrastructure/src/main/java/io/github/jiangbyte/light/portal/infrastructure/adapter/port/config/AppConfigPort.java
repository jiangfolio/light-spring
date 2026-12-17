package io.github.jiangbyte.light.portal.infrastructure.adapter.port.config;

import io.github.jiangbyte.light.infrastructure.cache.appcfg.AppConfigService;
import io.github.jiangbyte.light.portal.domain.shared.adapter.port.IAppConfigPort;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 动态配置读取端口实现。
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
}
