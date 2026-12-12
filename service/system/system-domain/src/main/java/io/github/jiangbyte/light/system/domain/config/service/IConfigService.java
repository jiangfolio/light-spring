package io.github.jiangbyte.light.system.domain.config.service;

import java.util.List;

/**
 * 系统配置领域服务：分组/键不变量与配置值校验规则。
 */
public interface IConfigService {

    /** 公开配置白名单键（硬编码，禁止按请求扩大暴露面）。 */
    List<String> publicKeys();

    /** 安全配置分组（仅安全配置页可见/可改）。 */
    List<String> securityGroups();

    /** 通用配置页允许点名的非安全分组。 */
    List<String> generalNamedGroups();

    boolean isSecurityGroup(String groupName);

    boolean isGeneralNamedGroup(String groupName);

    /** 是否密钥类配置：读脱敏、写空串保持原值。 */
    boolean isSecretConfigKey(String configKey);

    /** 变更存储安全相关键是否需要二次确认。 */
    boolean needsStorageSecurityReauth(List<String> keys);

    /** 按 value_type 校验单值。 */
    void validateValue(String valueType, String value);

    /** 按 key 校验整数边界。 */
    void validateBounds(String configKey, String valueType, String value);

    /** 校验枚举型 string 配置。 */
    void validateEnums(String configKey, String value);
}
