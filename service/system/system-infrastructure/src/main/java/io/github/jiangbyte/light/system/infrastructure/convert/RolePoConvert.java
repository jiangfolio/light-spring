package io.github.jiangbyte.light.system.infrastructure.convert;

import io.github.jiangbyte.light.system.domain.role.model.entity.RoleEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.SysRole;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 角色 PO ↔ 领域实体。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RolePoConvert {

    RoleEntity toEntity(SysRole po);

    SysRole toPo(RoleEntity entity);
}
