package io.github.jiangbyte.light.system.modular.auth.enums;

/**
 * 管理端邮箱验证码场景。
 */
public enum OtpScene {

    LOGIN("login"),
    BIND_EMAIL("bind_email");

    private final String code;

    OtpScene(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
