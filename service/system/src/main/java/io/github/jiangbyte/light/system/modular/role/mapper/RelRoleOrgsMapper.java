package io.github.jiangbyte.light.system.modular.role.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.modular.role.entity.RelRoleOrgs;

/**
 * 角色部门关联 Mapper。
 */
@Mapper
public interface RelRoleOrgsMapper extends BaseMapper<RelRoleOrgs> {
}
