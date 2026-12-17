package io.github.jiangbyte.light.portal.modular.audit.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.portal.modular.audit.entity.SysLoginLog;

/**
 * 登录审计日志数据访问。
 */
@Mapper
public interface SysLoginLogMapper extends BaseMapper<SysLoginLog> {

    /**
     * 取链尖上一行 row_hash（在调用方事务内执行，串行化并发追加）。
     */
    default String selectLastRowHashForUpdate() {
        SysLoginLog row =
                selectOne(
                        new LambdaQueryWrapper<SysLoginLog>()
                                .select(SysLoginLog::getRowHash)
                                .orderByDesc(SysLoginLog::getId));
        return row == null ? null : row.getRowHash();
    }
}
