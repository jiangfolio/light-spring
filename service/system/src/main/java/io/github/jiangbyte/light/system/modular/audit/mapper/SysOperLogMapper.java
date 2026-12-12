package io.github.jiangbyte.light.system.modular.audit.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.modular.audit.entity.SysOperLog;

@Mapper

public interface SysOperLogMapper extends BaseMapper<SysOperLog> {
}
