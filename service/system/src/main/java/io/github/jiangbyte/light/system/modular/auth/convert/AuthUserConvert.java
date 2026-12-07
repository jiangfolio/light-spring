package io.github.jiangbyte.light.system.modular.auth.convert;

import io.github.jiangbyte.light.common.convert.NumberStringConvert;
import io.github.jiangbyte.light.system.modular.auth.dto.AuthDtos.LoginUser;
import io.github.jiangbyte.light.system.modular.user.entity.SysUser;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/** 管理端登录用户信息转换。 */
@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    uses = NumberStringConvert.class)
public interface AuthUserConvert {

  /** 登录响应中的用户摘要。 */
  @Mapping(
      target = "email",
      expression = "java(user.getEmail() == null ? \"\" : user.getEmail())")
  LoginUser toLoginUser(SysUser user);
}
