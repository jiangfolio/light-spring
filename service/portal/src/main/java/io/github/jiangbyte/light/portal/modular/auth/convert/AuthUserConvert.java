package io.github.jiangbyte.light.portal.modular.auth.convert;

import io.github.jiangbyte.light.common.convert.NumberStringConvert;
import io.github.jiangbyte.light.portal.modular.auth.dto.LoginUser;
import io.github.jiangbyte.light.portal.modular.biz.user.entity.BizUser;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * 门户登录用户信息转换。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface AuthUserConvert {

    /**
     * 登录响应中的用户摘要。
     */
    @Mapping(
            target = "avatar",
            expression = "java(cn.hutool.core.util.StrUtil.blankToDefault(user.getAvatar(), \"\"))")
    @Mapping(target = "email", expression = "java(user.getEmail() == null ? \"\" : user.getEmail())")
    LoginUser toLoginUser(BizUser user);
}
