package io.github.jiangbyte.light.portal.domain.audit.adapter.repository;

import io.github.jiangbyte.light.portal.domain.audit.model.entity.AuditOutboxEntity;
import io.github.jiangbyte.light.portal.domain.audit.model.entity.LoginLogEntity;
import io.github.jiangbyte.light.portal.domain.audit.model.entity.OperLogEntity;

import java.time.LocalDateTime;

/**
 * 审计仓储端口：登录/操作日志链式写入与外箱事件读写。
 */
public interface IAuditRepository {

    /**
     * 锁定登录审计链尖并取上一行 row_hash；无历史行返回 null。
     */
    String selectLastLoginRowHashForUpdate();

    /**
     * 插入登录审计行（链延伸）。
     */
    void insertLoginLog(LoginLogEntity row);

    /**
     * 锁定操作审计链尖并取上一行 row_hash；无历史行返回 null。
     */
    String selectLastOperRowHashForUpdate();

    /**
     * 插入操作审计行（链延伸）。
     */
    void insertOperLog(OperLogEntity row);

    /**
     * 入队外箱事件，返回主键；异常由调用方处理。
     */
    long enqueue(AuditOutboxEntity event);

    /**
     * 回填外箱结果（仅待处理状态生效）。
     */
    void finishOutbox(long id, String result, String message, long latencyMs, LocalDateTime now);

    /**
     * 领取一条到期待处理外箱事件（FOR UPDATE SKIP LOCKED）；无可用事件返回 null。
     */
    AuditOutboxEntity findNextPending(LocalDateTime now, long finalizeWindowSeconds);

    /**
     * 标记事件处理中并延长租约；attempts 为本次（含）累计尝试次数。
     */
    void markProcessing(long id, int attempts, LocalDateTime lockedUntil, LocalDateTime now);

    /**
     * 标记重试等待或终态失败。
     */
    void markRetry(
            long id,
            boolean giveUp,
            String lastError,
            LocalDateTime nextRetryAt,
            LocalDateTime now);

    /**
     * 删除已成功封链的外箱事件。
     */
    void deleteOutbox(long id);

    /**
     * 按用户 ID 查询用户名（审计元信息）；不存在返回空串。
     */
    String findUsername(long userId);
}
