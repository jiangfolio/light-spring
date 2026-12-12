package io.github.jiangbyte.light.system.modular.config.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.modular.config.entity.SysConfig;

@Mapper

public interface SysConfigMapper extends BaseMapper<SysConfig> {
}
