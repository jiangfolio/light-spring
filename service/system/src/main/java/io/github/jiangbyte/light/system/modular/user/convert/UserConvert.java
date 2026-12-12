package io.github.jiangbyte.light.system.modular.user.convert;

import io.github.jiangbyte.light.common.convert.NumberStringConvert;
import io.github.jiangbyte.light.system.modular.user.dto.UserItem;
import io.github.jiangbyte.light.system.modular.user.entity.SysUser;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 系统用户实体 → 出站 DTO。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface UserConvert {

    /**
     * 用户列表/详情行（含角色 ID 列表）。
     */
    UserItem toItem(SysUser user, List<Long> roleIds);
}
