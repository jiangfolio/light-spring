package io.github.jiangbyte.light.system.modular.session.enums;

/**
 * 会话域：管理端 / 门户。
 */
public enum SessionRealm {

    ADMIN("admin"),
    PORTAL("portal");

    private final String code;

    SessionRealm(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
