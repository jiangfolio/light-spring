package io.github.jiangbyte.light.portal.domain.config.service;

import io.github.jiangbyte.light.portal.domain.config.adapter.repository.IConfigRepository;
import io.github.jiangbyte.light.portal.domain.config.model.entity.ConfigEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 配置领域服务：公开白名单与稳定排序。
 */
@Service
@RequiredArgsConstructor
public class ConfigService implements IConfigService {

    /**
     * 允许公开的白名单键（禁止暴露存储密钥等敏感配置）。
     */
    private static final List<String> PUBLIC_KEYS =
            List.of(
                    "auth.password_min_len",
                    "auth.password_complexity_enabled",
                    "captcha.length",
                    "otp.email_length");

    private final IConfigRepository repository;

    /**
     * 按白名单顺序返回启用中的公开配置（缺失项跳过）。
     */
    @Override
    public List<ConfigEntity> listPublic() {
        List<ConfigEntity> rows = repository.listEnabled(PUBLIC_KEYS);
        Map<String, ConfigEntity> byKey =
                rows.stream()
                        .collect(Collectors.toMap(ConfigEntity::getConfigKey, Function.identity(), (a, b) -> a));
        List<ConfigEntity> ordered = new ArrayList<>(PUBLIC_KEYS.size());
        for (String key : PUBLIC_KEYS) {
            ConfigEntity row = byKey.get(key);
            if (row != null) {
                ordered.add(row);
            }
        }
        return ordered;
    }
}
