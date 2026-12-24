package io.github.jiangbyte.light.system.modular.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.modular.job.entity.SysJobLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 定时任务执行日志 Mapper。
 */
@Mapper
public interface SysJobLogMapper extends BaseMapper<SysJobLog> {
}
