package io.github.jiangbyte.light.system.infrastructure.dao.user;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.SysPasswordHistory;

@Mapper

public interface SysPasswordHistoryMapper extends BaseMapper<SysPasswordHistory> {
}
