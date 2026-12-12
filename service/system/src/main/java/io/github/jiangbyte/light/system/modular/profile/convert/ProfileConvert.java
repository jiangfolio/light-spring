package io.github.jiangbyte.light.system.modular.profile.convert;

import io.github.jiangbyte.light.common.convert.NumberStringConvert;
import io.github.jiangbyte.light.system.modular.profile.dto.ProfileMeResp;
import io.github.jiangbyte.light.system.modular.user.entity.SysUser;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * 管理端个人中心：SysUser → ProfileMeResp（orgName 由调用方补齐）。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface ProfileConvert {

    /**
     * 当前用户信息；orgName 忽略，由 Service 查询后写入。
     */
    @Mapping(target = "orgName", ignore = true)
    ProfileMeResp toMe(SysUser user);
}
