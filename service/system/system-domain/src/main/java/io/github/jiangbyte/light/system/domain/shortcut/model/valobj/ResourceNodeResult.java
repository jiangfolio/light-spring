package io.github.jiangbyte.light.system.domain.shortcut.model.valobj;

import lombok.Data;

/**
 * 快捷入口关联的菜单资源只读模型：仅暴露展示与父链解析所需字段。
 */
@Data
public class ResourceNodeResult {
    private Long id;
    private Long parentId;
    private String name;
    private String path;
    private String type;
    private Integer status;
    private String icon;
}
