package io.github.jiangbyte.light.system.modular.audit.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.modular.audit.entity.SysLoginLog;

@Mapper

public interface SysLoginLogMapper extends BaseMapper<SysLoginLog> {
}
