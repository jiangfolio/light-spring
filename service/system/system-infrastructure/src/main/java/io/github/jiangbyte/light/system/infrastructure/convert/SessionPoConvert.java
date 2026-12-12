package io.github.jiangbyte.light.system.infrastructure.convert;

import io.github.jiangbyte.light.system.domain.session.model.entity.SessionUserEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.SysUser;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 系统用户 PO → 会话管理只读用户视图。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SessionPoConvert {

    SessionUserEntity toEntity(SysUser po);
}
