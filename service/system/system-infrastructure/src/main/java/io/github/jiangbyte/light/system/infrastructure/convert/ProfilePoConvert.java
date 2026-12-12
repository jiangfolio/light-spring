package io.github.jiangbyte.light.system.infrastructure.convert;

import io.github.jiangbyte.light.system.domain.profile.model.entity.ProfileEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.SysUser;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * 用户 PO ↔ 个人中心领域实体转换（组织名由仓储补齐）。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ProfilePoConvert {

    @Mapping(target = "orgName", ignore = true)
    ProfileEntity toEntity(SysUser po);

    SysUser toPo(ProfileEntity entity);
}
