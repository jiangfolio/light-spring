package io.github.jiangbyte.light.system.domain.biz.user.enums;

/**
 * 门户用户状态：0 停用 / 1 启用。
 */
public enum UserStatus {

    DISABLED(0),
    ENABLED(1);

    private final int code;

    UserStatus(int code) {
        this.code = code;
    }

    public int code() {
        return code;
    }

    public boolean enabled() {
        return this == ENABLED;
    }

    public static UserStatus of(Integer raw) {
        return raw != null && raw == 1 ? ENABLED : DISABLED;
    }
}
