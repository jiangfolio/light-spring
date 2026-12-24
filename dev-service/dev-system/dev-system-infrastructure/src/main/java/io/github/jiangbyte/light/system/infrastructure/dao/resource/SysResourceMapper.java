package io.github.jiangbyte.light.system.infrastructure.dao.resource;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.resource.po.SysResource;

@Mapper

public interface SysResourceMapper extends BaseMapper<SysResource> {
}
