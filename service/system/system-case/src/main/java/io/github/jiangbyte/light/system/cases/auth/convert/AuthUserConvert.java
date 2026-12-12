package io.github.jiangbyte.light.system.cases.auth.convert;

import io.github.jiangbyte.light.types.convert.NumberStringConvert;
import io.github.jiangbyte.light.system.api.auth.dto.LoginUser;
import io.github.jiangbyte.light.system.domain.auth.model.entity.AuthUserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * 管理端登录用户信息转换。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface AuthUserConvert {

    /**
     * 登录响应中的用户摘要。
     */
    @Mapping(target = "email", expression = "java(user.getEmail() == null ? \"\" : user.getEmail())")
    LoginUser toLoginUser(AuthUserEntity user);
}
