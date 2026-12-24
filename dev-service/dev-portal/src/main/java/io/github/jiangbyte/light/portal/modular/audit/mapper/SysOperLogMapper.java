package io.github.jiangbyte.light.portal.modular.audit.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.portal.modular.audit.entity.SysOperLog;

import java.util.List;

/**
 * 操作审计日志数据访问。
 */
@Mapper
public interface SysOperLogMapper extends BaseMapper<SysOperLog> {

    /**
     * 取链尖上一行 row_hash（在调用方事务内执行，串行化并发追加）。
     */
    default String selectLastRowHashForUpdate() {
        // selectOne 多于一行会抛错，链尾只取最新 1 条
        List<SysOperLog> rows =
                selectPage(
                                new Page<>(1, 1, false),
                                new LambdaQueryWrapper<SysOperLog>()
                                        .select(SysOperLog::getRowHash)
                                        .orderByDesc(SysOperLog::getId))
                        .getRecords();
        SysOperLog row = rows == null || rows.isEmpty() ? null : rows.get(0);
        return row == null ? null : row.getRowHash();
    }
}
