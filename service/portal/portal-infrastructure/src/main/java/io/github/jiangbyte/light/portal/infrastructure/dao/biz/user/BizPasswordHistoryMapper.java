package io.github.jiangbyte.light.portal.infrastructure.dao.biz.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.portal.infrastructure.dao.biz.user.po.BizPasswordHistory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BizPasswordHistoryMapper extends BaseMapper<BizPasswordHistory> {
}
