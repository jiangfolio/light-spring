package io.github.jiangbyte.light.system.modular.resource.enums;

import java.util.List;

/**
 * 资源类型：目录 / 菜单 / 按钮。
 */
public enum ResourceType {

    DIRECTORY("directory"),
    MENU("menu"),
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
