package io.github.jiangbyte.light.system.infrastructure.dao.role;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.RelRoleOrgs;

/**
 * 角色部门关联 Mapper。
 */
@Mapper
public interface RelRoleOrgsMapper extends BaseMapper<RelRoleOrgs> {
}
