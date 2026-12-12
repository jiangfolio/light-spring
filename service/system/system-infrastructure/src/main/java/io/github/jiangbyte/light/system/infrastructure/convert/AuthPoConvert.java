package io.github.jiangbyte.light.system.infrastructure.convert;

import io.github.jiangbyte.light.system.domain.auth.model.entity.AuthUserEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.SysUser;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 认证用户 PO ↔ 领域实体转换。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AuthPoConvert {

    AuthUserEntity toEntity(SysUser po);

    SysUser toPo(AuthUserEntity entity);
}
