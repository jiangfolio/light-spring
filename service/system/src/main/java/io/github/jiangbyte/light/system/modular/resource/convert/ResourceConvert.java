package io.github.jiangbyte.light.system.modular.resource.convert;

import io.github.jiangbyte.light.common.convert.NumberStringConvert;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourceItem;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourceNode;
import io.github.jiangbyte.light.system.modular.resource.entity.SysResource;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * 资源实体 → 出站 DTO。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface ResourceConvert {

    /**
     * 资源列表/详情行。
     */
    @Mapping(
            target = "permCode",
            expression = "java(cn.hutool.core.util.StrUtil.blankToDefault(res.getPermCode(), \"\"))")
    ResourceItem toItem(SysResource res);

    /**
     * 树节点扁平字段；children 由 Service 递归挂载。
     */
    @Mapping(target = "children", ignore = true)
    @Mapping(
            target = "permCode",
            expression = "java(cn.hutool.core.util.StrUtil.blankToDefault(res.getPermCode(), \"\"))")
    ResourceNode toNode(SysResource res);
}
