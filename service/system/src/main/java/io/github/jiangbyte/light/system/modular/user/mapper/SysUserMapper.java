package io.github.jiangbyte.light.system.modular.user.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.modular.user.entity.SysUser;

@Mapper

public interface SysUserMapper extends BaseMapper<SysUser> {
}
