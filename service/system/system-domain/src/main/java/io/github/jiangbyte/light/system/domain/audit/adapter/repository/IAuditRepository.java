package io.github.jiangbyte.light.system.domain.audit.adapter.repository;

import io.github.jiangbyte.light.system.domain.audit.model.entity.AuditOutboxEntity;
import io.github.jiangbyte.light.system.domain.audit.model.entity.LoginLogEntity;
import io.github.jiangbyte.light.system.domain.audit.model.entity.OperLogEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审计仓储端口：领域只声明「要存什么/取什么」，实现落在 infrastructure。
 */
public interface IAuditRepository {

    /** 登录日志分页（用户名 / 结果过滤，按 id 倒序）。 */
    PageResult<LoginLogEntity> pageLogin(
            long page, long pageSize, String username, String result);

    /** 我的登录日志分页（按不可变 user_id 过滤）。 */
    PageResult<LoginLogEntity> pageLoginByUser(
            long page, long pageSize, long userId, String result);

    /** 操作日志分页（用户名 / 模块 / 结果过滤，按 id 倒序）。 */
    PageResult<OperLogEntity> pageOper(
            long page, long pageSize, String username, String module, String result);

    /** 我的操作日志分页（按不可变 user_id 过滤）。 */
    PageResult<OperLogEntity> pageOperByUser(
            long page, long pageSize, long userId, String module, String result);

    /** 按时间半开区间 [begin, end) 导出登录日志（按 id 倒序、有界）。 */
    List<LoginLogEntity> exportLogin(
            String username, String result, LocalDateTime begin, LocalDateTime end, int limit);

    /** 按时间半开区间 [begin, end) 导出操作日志（按 id 倒序、有界）。 */
    List<OperLogEntity> exportOper(
            String username,
            String module,
            String result,
            LocalDateTime begin,
            LocalDateTime end,
            int limit);

    /** 最近 N 条登录日志（按 id 倒序，供完整性巡检恢复时间正序）。 */
    List<LoginLogEntity> recentLoginLogs(int limit);

    /** 最近 N 条操作日志（按 id 倒序，供完整性巡检恢复时间正序）。 */
    List<OperLogEntity> recentOperLogs(int limit);

    /** 待处理外箱事件（按 id 升序、有界）。 */
    List<AuditOutboxEntity> findPendingOutbox(int limit);

    /** 标记外箱事件为处理中并递增尝试次数。 */
    void markOutboxProcessing(long id, int attempts, LocalDateTime lockedUntil);

    /** 删除已落库的外箱事件。 */
    void deleteOutbox(long id);
}
