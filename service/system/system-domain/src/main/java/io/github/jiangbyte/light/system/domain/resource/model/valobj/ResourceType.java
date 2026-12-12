package io.github.jiangbyte.light.system.domain.resource.model.valobj;

import java.util.List;

/**
 * 资源类型值对象：目录 / 菜单 / 按钮。
 */
public enum ResourceType {

    /** 目录。 */
    DIRECTORY("directory"),

    /** 菜单。 */
    MENU("menu"),

    /** 按钮（仅承载权限码，不参与树形展示）。 */
    BUTTON("button");

    private final String code;

    ResourceType(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    /**
     * 按编码解析；未知编码返回 {@code null}。
     */
    public static ResourceType of(String code) {
        for (ResourceType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 树形列表仅展示目录与菜单。
     */
    public static List<String> treeCodes() {
        return List.of(DIRECTORY.code, MENU.code);
    }
}
