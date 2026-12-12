package io.github.jiangbyte.light.system.cases.role.convert;

import io.github.jiangbyte.light.system.api.role.dto.RoleItem;
import io.github.jiangbyte.light.system.domain.role.model.entity.RoleEntity;
import io.github.jiangbyte.light.types.convert.NumberStringConvert;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 角色领域实体 → 出站 DTO。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface RoleConvert {

    /**
     * 角色列表/详情行（含组织与资源 ID 列表）。
     */
    RoleItem toItem(RoleEntity role, List<Long> orgIds, List<Long> resourceIds);
}
