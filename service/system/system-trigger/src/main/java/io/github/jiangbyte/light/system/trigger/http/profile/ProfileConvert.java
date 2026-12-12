package io.github.jiangbyte.light.system.trigger.http.profile;

import io.github.jiangbyte.light.system.api.profile.dto.ProfileMeResp;
import io.github.jiangbyte.light.system.domain.profile.model.entity.ProfileEntity;
import io.github.jiangbyte.light.types.convert.NumberStringConvert;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 领域实体 → 个人中心响应（入站适配层转换）。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface ProfileConvert {

    ProfileMeResp toMe(ProfileEntity profile);
}
