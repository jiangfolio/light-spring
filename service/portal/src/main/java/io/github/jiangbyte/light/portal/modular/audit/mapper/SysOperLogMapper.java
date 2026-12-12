package io.github.jiangbyte.light.portal.modular.audit.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.portal.modular.audit.entity.SysOperLog;

import java.util.List;

/**
 * 操作审计日志数据访问。
 */
@Mapper
public interface SysOperLogMapper extends BaseMapper<SysOperLog> {

    /**
     * 锁定链尖取上一行哈希。用 ORM 条件构造器 + `FOR UPDATE` 尾片段（行锁无 Wrapper API 可表达，故保留尾片段）。
     */
    default String selectLastRowHashForUpdate() {
        List<SysOperLog> rows =
                selectList(
                        new LambdaQueryWrapper<SysOperLog>()
                                .select(SysOperLog::getRowHash)
                                .orderByDesc(SysOperLog::getId)
                                .last("LIMIT 1 FOR UPDATE"));
        return rows.isEmpty() ? null : rows.get(0).getRowHash();
    }
}
