package io.github.jiangbyte.light.system.cases.shortcut.convert;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.api.shortcut.dto.ShortcutItem;
import io.github.jiangbyte.light.system.domain.shortcut.model.entity.ShortcutEntity;
import io.github.jiangbyte.light.system.domain.shortcut.model.valobj.ResourceNode;
import io.github.jiangbyte.light.types.convert.NumberStringConvert;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

/**
 * 快捷入口领域实体 → 出站 DTO（关联资源展示字段）。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface ShortcutConvert {

    /**
     * 快捷入口行；资源缺失时标题/路径/图标置空串占位。
     */
    @Mapping(target = "id", source = "shortcut.id")
    @Mapping(target = "resourceId", source = "shortcut.resourceId")
    @Mapping(target = "sort", source = "shortcut.sort")
    @Mapping(target = "createdAt", source = "shortcut.createdAt")
    @Mapping(target = "updatedAt", source = "shortcut.updatedAt")
    @Mapping(target = "title", ignore = true)
    @Mapping(target = "path", ignore = true)
    @Mapping(target = "icon", ignore = true)
    ShortcutItem toItem(ShortcutEntity shortcut, ResourceNode resource);

    /**
     * 从关联资源补齐展示字段（资源被删则保留空占位）。
     */
    @AfterMapping
    default void fillResourceFields(
            ShortcutEntity shortcut, ResourceNode resource, @MappingTarget ShortcutItem item) {
        item.setTitle(resource == null ? "" : StrUtil.blankToDefault(resource.getName(), ""));
        item.setPath(resource == null ? "" : resource.getPath());
        item.setIcon(resource == null ? "" : resource.getIcon());
    }
}
