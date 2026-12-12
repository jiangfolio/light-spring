package io.github.jiangbyte.light.system.infrastructure.dao.user;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.SysUser;

@Mapper

public interface SysUserMapper extends BaseMapper<SysUser> {
}
