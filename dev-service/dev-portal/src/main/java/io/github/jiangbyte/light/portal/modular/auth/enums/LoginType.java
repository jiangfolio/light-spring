package io.github.jiangbyte.light.portal.modular.auth.enums;

/**
 * 门户登录方式：账密 / 邮箱验证码。
 */
public enum LoginType {

    PASSWORD("password"),
    EMAIL_OTP("email_otp");

    private final String code;

    LoginType(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    /**
     * 解析登录方式；空白按账密。未知返回 null。
     */
    public static LoginType of(String raw) {
        if (raw == null || raw.isBlank()) {
            return PASSWORD;
        }
        String v = raw.trim();
        for (LoginType type : values()) {
            if (type.code.equals(v)) {
                return type;
            }
        }
        return null;
    }
}
