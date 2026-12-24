package io.github.jiangbyte.light.portal.infrastructure.dao.audit;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.portal.infrastructure.dao.audit.po.SysLoginLog;

/**
 * 登录审计日志数据访问：条件查询由仓储适配器统一构造。
 */
@Mapper
public interface SysLoginLogMapper extends BaseMapper<SysLoginLog> {
}
