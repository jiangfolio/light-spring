package io.github.jiangbyte.light.system.infrastructure.dao.audit;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.audit.po.SysOperLog;

@Mapper

public interface SysOperLogMapper extends BaseMapper<SysOperLog> {
}
