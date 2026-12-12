package io.github.jiangbyte.light.portal.trigger.http.profile;

import io.github.jiangbyte.light.portal.api.profile.dto.MeResp;
import io.github.jiangbyte.light.portal.domain.profile.model.entity.ProfileEntity;
import io.github.jiangbyte.light.types.convert.NumberStringConvert;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * 门户个人中心：ProfileEntity → MeResp（入站适配层转换）。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface ProfileConvert {

    /**
     * 当前用户信息（空头像/邮箱统一空串）。
     */
    @Mapping(
            target = "avatar",
            expression = "java(cn.hutool.core.util.StrUtil.blankToDefault(user.getAvatar(), \"\"))")
    @Mapping(target = "email", expression = "java(user.getEmail() == null ? \"\" : user.getEmail())")
    @Mapping(
            target = "status",
            expression = "java(user.getStatus() == null ? \"\" : String.valueOf(user.getStatus()))")
    MeResp toMe(ProfileEntity user);
}
