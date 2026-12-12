package io.github.jiangbyte.light.system.infrastructure.dao.role;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.SysRole;

@Mapper

public interface SysRoleMapper extends BaseMapper<SysRole> {
}
