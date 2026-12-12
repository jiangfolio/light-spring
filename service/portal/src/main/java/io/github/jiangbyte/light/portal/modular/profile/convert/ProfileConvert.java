package io.github.jiangbyte.light.portal.modular.profile.convert;

import io.github.jiangbyte.light.common.convert.NumberStringConvert;
import io.github.jiangbyte.light.portal.modular.biz.user.entity.BizUser;
import io.github.jiangbyte.light.portal.modular.profile.dto.MeResp;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * 门户个人中心：BizUser → MeResp。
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
    MeResp toMe(BizUser user);
}
