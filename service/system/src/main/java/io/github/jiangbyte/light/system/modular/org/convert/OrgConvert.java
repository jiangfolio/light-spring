package io.github.jiangbyte.light.system.modular.org.convert;

import io.github.jiangbyte.light.common.convert.NumberStringConvert;
import io.github.jiangbyte.light.system.modular.org.dto.OrgItem;
import io.github.jiangbyte.light.system.modular.org.dto.OrgNode;
import io.github.jiangbyte.light.system.modular.org.entity.SysOrg;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * 组织实体 → 出站 DTO。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface OrgConvert {

    /**
     * 组织列表/详情行。
     */
    OrgItem toItem(SysOrg org);

    /**
     * 树节点扁平字段；children 由 Service 递归挂载。
     */
    @Mapping(target = "children", ignore = true)
    OrgNode toNode(SysOrg org);
}
