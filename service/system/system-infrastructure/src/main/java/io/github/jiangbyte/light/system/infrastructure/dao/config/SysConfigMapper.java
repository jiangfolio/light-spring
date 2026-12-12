package io.github.jiangbyte.light.system.infrastructure.dao.config;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.config.po.SysConfig;

@Mapper

public interface SysConfigMapper extends BaseMapper<SysConfig> {
}
