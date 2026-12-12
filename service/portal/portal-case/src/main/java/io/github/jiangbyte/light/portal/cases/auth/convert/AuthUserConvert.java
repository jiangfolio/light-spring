package io.github.jiangbyte.light.portal.cases.auth.convert;

import io.github.jiangbyte.light.portal.api.auth.dto.LoginUser;
import io.github.jiangbyte.light.portal.domain.auth.model.entity.AuthUserEntity;
import io.github.jiangbyte.light.types.convert.NumberStringConvert;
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
    LoginUser toLoginUser(AuthUserEntity user);
}
