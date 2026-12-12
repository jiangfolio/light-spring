package io.github.jiangbyte.light.system.cases.user.convert;

import io.github.jiangbyte.light.system.api.resource.dto.ResourceNode;
import io.github.jiangbyte.light.system.api.user.dto.UserItem;
import io.github.jiangbyte.light.system.domain.user.model.entity.ResourceEntity;
import io.github.jiangbyte.light.system.domain.user.model.entity.UserEntity;
import io.github.jiangbyte.light.types.convert.NumberStringConvert;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * 用户领域实体 → 出站 DTO。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface UserConvert {

    /**
     * 用户列表/详情行（含角色 ID 列表）。
     */
    UserItem toItem(UserEntity user, List<Long> roleIds);

    /**
     * 资源树节点扁平字段；children 由 Service 递归挂载。
     */
    @Mapping(target = "children", ignore = true)
    @Mapping(
            target = "permCode",
            expression = "java(cn.hutool.core.util.StrUtil.blankToDefault(res.getPermCode(), \"\"))")
    ResourceNode toNode(ResourceEntity res);
}
