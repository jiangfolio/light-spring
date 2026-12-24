package io.github.jiangbyte.light.system.infrastructure.dao.biz.user;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.biz.user.po.BizPasswordHistory;

@Mapper

public interface BizPasswordHistoryMapper extends BaseMapper<BizPasswordHistory> {
}
