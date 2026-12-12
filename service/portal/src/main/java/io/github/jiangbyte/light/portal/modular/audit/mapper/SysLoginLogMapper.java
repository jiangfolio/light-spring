package io.github.jiangbyte.light.portal.modular.audit.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.portal.modular.audit.entity.SysLoginLog;

import java.util.List;

/**
 * 登录审计日志数据访问。
 */
@Mapper
public interface SysLoginLogMapper extends BaseMapper<SysLoginLog> {

    /**
     * 锁定链尖取上一行哈希。用 ORM 条件构造器 + `FOR UPDATE` 尾片段（行锁无 Wrapper API 可表达，故保留尾片段）。
     */
    default String selectLastRowHashForUpdate() {
        List<SysLoginLog> rows =
                selectList(
                        new LambdaQueryWrapper<SysLoginLog>()
                                .select(SysLoginLog::getRowHash)
                                .orderByDesc(SysLoginLog::getId)
                                .last("LIMIT 1 FOR UPDATE"));
        return rows.isEmpty() ? null : rows.get(0).getRowHash();
    }
}
