package io.github.jiangbyte.light.system.domain.resource.enums;

import java.util.List;

/**
 * 资源类型：目录 / 菜单 / 按钮。
 */
public enum ResourceType {

    /** 目录。 */
    DIRECTORY("directory"),

    /** 菜单。 */
    MENU("menu"),

    /** 按钮（权限码，挂在菜单下）。 */
    BUTTON("button");

    private final String code;

    ResourceType(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    public boolean matches(String raw) {
        return code.equals(raw);
    }

    /**
     * 按编码解析；未知编码返回 {@code null}。
     */
    public static ResourceType of(String code) {
        if (code == null) {
            return null;
        }
        for (ResourceType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 全部合法类型编码。
     */
    public static List<String> codes() {
        return List.of(DIRECTORY.code, MENU.code, BUTTON.code);
    }
}
