package io.github.jiangbyte.light.system.domain.shared.adapter.port;

import java.util.Map;

/**
 * 配置项校验端口。
 */
public interface IConfigValidationPort {

    boolean isSecretConfigKey(String key);

    String maskTail(String raw, int keep);

    void validateValue(String valueType, String value);

    void validateBounds(String key, String valueType, String value);

    void validateEnums(String key, String value);

    void validateStorageAccessMode(Map<String, String> submitted);

    void validateStorageProviderSecrets(Map<String, String> submitted);

    void validateIdleVsTokenTTL(Map<String, String> submitted);
}
