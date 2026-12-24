package io.github.jiangbyte.light.portal.modular.audit.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.portal.modular.audit.entity.SysLoginLog;

import java.util.List;

/**
 * 登录审计日志数据访问。
 */
@Mapper
public interface SysLoginLogMapper extends BaseMapper<SysLoginLog> {

    /**
     * 取链尖上一行 row_hash（在调用方事务内执行，串行化并发追加）。
     */
    default String selectLastRowHashForUpdate() {
        // selectOne 多于一行会抛错，链尾只取最新 1 条
        List<SysLoginLog> rows =
                selectPage(
                                new Page<>(1, 1, false),
                                new LambdaQueryWrapper<SysLoginLog>()
                                        .select(SysLoginLog::getRowHash)
                                        .orderByDesc(SysLoginLog::getId))
                        .getRecords();
        SysLoginLog row = rows == null || rows.isEmpty() ? null : rows.get(0);
        return row == null ? null : row.getRowHash();
    }
}
