package io.github.jiangbyte.light.system.modular.user.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.modular.user.entity.SysPasswordHistory;

@Mapper

public interface SysPasswordHistoryMapper extends BaseMapper<SysPasswordHistory> {
}
