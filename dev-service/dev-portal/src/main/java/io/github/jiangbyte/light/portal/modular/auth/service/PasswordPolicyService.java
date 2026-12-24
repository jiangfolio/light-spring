package io.github.jiangbyte.light.portal.modular.auth.service;

import io.github.jiangbyte.light.common.core.password.PasswordPolicy;
import io.github.jiangbyte.light.portal.modular.config.model.SysConfigReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 密码策略校验：委托 common 纯算法，策略值来自 sys_config 公开键；注册、改密、找回重置共用同一套规则。
 */
@Service
@RequiredArgsConstructor
public class PasswordPolicyService {

    /**
     * 密码最小长度配置键
     */
    private static final String KEY_MIN_LEN = "auth.password_min_len";

    /**
     * 复杂度开关配置键
     */
    private static final String KEY_COMPLEXITY = "auth.password_complexity_enabled";

    private final SysConfigReader sysConfigReader;

    /**
     * 校验明文新密码，不合法直接抛业务异常。
     */
    public void validate(String plain) {
        int minLen = sysConfigReader.intValue(KEY_MIN_LEN, 8);
        boolean complexityEnabled = sysConfigReader.boolValue(KEY_COMPLEXITY, true);
        PasswordPolicy.validate(plain, minLen, complexityEnabled);
    }
}
