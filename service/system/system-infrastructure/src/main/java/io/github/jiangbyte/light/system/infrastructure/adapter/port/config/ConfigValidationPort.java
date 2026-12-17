package io.github.jiangbyte.light.system.infrastructure.adapter.port.config;

import io.github.jiangbyte.light.system.domain.shared.adapter.port.IConfigValidationPort;
import io.github.jiangbyte.light.system.infrastructure.support.ConfigValidator;

import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 配置项校验端口实现。
 */
@Component
@RequiredArgsConstructor
public class ConfigValidationPort implements IConfigValidationPort {

    private final ConfigValidator validator;

    @Override
    public boolean isSecretConfigKey(String key) {
        return ConfigValidator.isSecretConfigKey(key);
    }

    @Override
    public String maskTail(String raw, int keep) {
        return ConfigValidator.maskTail(raw, keep);
    }

    @Override
    public void validateValue(String valueType, String value) {
        ConfigValidator.validateValue(valueType, value);
    }

    @Override
    public void validateBounds(String key, String valueType, String value) {
        ConfigValidator.validateBounds(key, valueType, value);
    }

    @Override
    public void validateEnums(String key, String value) {
        ConfigValidator.validateEnums(key, value);
    }

    @Override
    public void validateStorageAccessMode(Map<String, String> submitted) {
        validator.validateStorageAccessMode(submitted);
    }

    @Override
    public void validateStorageProviderSecrets(Map<String, String> submitted) {
        validator.validateStorageProviderSecrets(submitted);
    }

    @Override
    public void validateIdleVsTokenTTL(Map<String, String> submitted) {
        validator.validateIdleVsTokenTTL(submitted);
    }
}
