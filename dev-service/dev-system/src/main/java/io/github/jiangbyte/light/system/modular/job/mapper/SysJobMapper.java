package io.github.jiangbyte.light.system.modular.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.modular.job.entity.SysJob;
import org.apache.ibatis.annotations.Mapper;

/**
 * 定时任务 Mapper。
 */
@Mapper
public interface SysJobMapper extends BaseMapper<SysJob> {
}
