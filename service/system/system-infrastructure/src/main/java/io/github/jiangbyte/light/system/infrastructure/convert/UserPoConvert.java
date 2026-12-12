package io.github.jiangbyte.light.system.infrastructure.convert;

import io.github.jiangbyte.light.system.domain.user.model.entity.ResourceEntity;
import io.github.jiangbyte.light.system.domain.user.model.entity.RoleEntity;
import io.github.jiangbyte.light.system.domain.user.model.entity.UserEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.resource.po.SysResource;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.SysRole;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.SysUser;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 用户/角色/资源 PO ↔ 领域实体转换。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserPoConvert {

    UserEntity toEntity(SysUser po);

    SysUser toPo(UserEntity entity);

    RoleEntity toRoleEntity(SysRole po);

    ResourceEntity toResourceEntity(SysResource po);
}
