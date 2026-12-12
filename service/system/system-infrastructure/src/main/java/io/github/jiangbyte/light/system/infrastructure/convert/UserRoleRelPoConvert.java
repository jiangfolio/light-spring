package io.github.jiangbyte.light.system.infrastructure.convert;

import io.github.jiangbyte.light.system.domain.user.model.entity.UserRoleRelEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.RelUserRole;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 用户-角色关联 PO ↔ 领域实体。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserRoleRelPoConvert {

    UserRoleRelEntity toEntity(RelUserRole po);

    RelUserRole toPo(UserRoleRelEntity entity);
}
