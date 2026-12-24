package io.github.jiangbyte.light.portal.infrastructure.dao.audit;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.portal.infrastructure.dao.audit.po.SysAuditOutbox;

@Mapper

public interface SysAuditOutboxMapper extends BaseMapper<SysAuditOutbox> {
}
