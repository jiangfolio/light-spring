package io.github.jiangbyte.light.system.infrastructure.convert;

import io.github.jiangbyte.light.system.domain.user.model.entity.RoleEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.SysRole;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 用户上下文只读角色视图 → 保护校验所需角色 PO。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserLookupPoConvert {

    SysRole toSysRole(RoleEntity role);

    List<SysRole> toSysRoles(List<RoleEntity> roles);
}
