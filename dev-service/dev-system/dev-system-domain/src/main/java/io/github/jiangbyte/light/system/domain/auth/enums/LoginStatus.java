package io.github.jiangbyte.light.system.domain.auth.enums;

/**
 * 登录准入状态。
 */
public enum LoginStatus {

    /** 允许登录。 */
    ALLOWED,

    /** 账号已停用。 */
    DISABLED,

    /** 账号处于锁定期。 */
    LOCKED
}
