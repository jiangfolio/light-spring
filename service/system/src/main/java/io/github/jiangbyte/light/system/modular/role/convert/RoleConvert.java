package io.github.jiangbyte.light.system.modular.role.convert;

import io.github.jiangbyte.light.common.convert.NumberStringConvert;
import io.github.jiangbyte.light.system.modular.role.dto.RoleItem;
import io.github.jiangbyte.light.system.modular.role.entity.SysRole;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 角色实体 → 出站 DTO。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface RoleConvert {

    /**
     * 角色列表/详情行（含组织与资源 ID 列表）。
     */
    RoleItem toItem(SysRole role, List<Long> orgIds, List<Long> resourceIds);
}
