package io.github.jiangbyte.light.system.infrastructure.dao.audit;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.audit.po.SysLoginLog;

@Mapper

public interface SysLoginLogMapper extends BaseMapper<SysLoginLog> {
}
