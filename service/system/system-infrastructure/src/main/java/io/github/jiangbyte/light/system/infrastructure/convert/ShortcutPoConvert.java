package io.github.jiangbyte.light.system.infrastructure.convert;

import io.github.jiangbyte.light.system.domain.shortcut.model.entity.ShortcutEntity;
import io.github.jiangbyte.light.system.domain.shortcut.model.valobj.ResourceNode;
import io.github.jiangbyte.light.system.infrastructure.dao.resource.po.SysResource;
import io.github.jiangbyte.light.system.infrastructure.dao.shortcut.po.SysShortcut;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 快捷入口 PO ↔ 领域实体；菜单资源 PO → 只读模型。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ShortcutPoConvert {

    ShortcutEntity toEntity(SysShortcut po);

    SysShortcut toPo(ShortcutEntity entity);

    ResourceNode toResourceNode(SysResource po);
}
