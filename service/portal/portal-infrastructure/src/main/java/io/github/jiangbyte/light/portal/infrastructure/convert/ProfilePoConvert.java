package io.github.jiangbyte.light.portal.infrastructure.convert;

import io.github.jiangbyte.light.portal.domain.profile.model.entity.ProfileAvatarFileEntity;
import io.github.jiangbyte.light.portal.domain.profile.model.entity.ProfileEntity;
import io.github.jiangbyte.light.portal.infrastructure.dao.biz.user.po.BizUser;
import io.github.jiangbyte.light.portal.infrastructure.dao.file.po.BizFile;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 个人中心 PO ↔ 领域实体。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ProfilePoConvert {

    ProfileEntity toEntity(BizUser po);

    BizUser toPo(ProfileEntity entity);

    ProfileAvatarFileEntity toAvatarFileEntity(BizFile po);
}
