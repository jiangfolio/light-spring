package io.github.jiangbyte.light.portal.infrastructure.adapter.repository.audit;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.portal.domain.audit.adapter.repository.IAuditRepository;
import io.github.jiangbyte.light.portal.domain.audit.model.entity.AuditOutboxEntity;
import io.github.jiangbyte.light.portal.domain.audit.model.entity.LoginLogEntity;
import io.github.jiangbyte.light.portal.domain.audit.model.entity.OperLogEntity;
import io.github.jiangbyte.light.portal.infrastructure.dao.audit.SysAuditOutboxMapper;
import io.github.jiangbyte.light.portal.infrastructure.dao.audit.SysLoginLogMapper;
import io.github.jiangbyte.light.portal.infrastructure.dao.audit.SysOperLogMapper;
import io.github.jiangbyte.light.portal.infrastructure.dao.audit.po.SysAuditOutbox;
import io.github.jiangbyte.light.portal.infrastructure.dao.audit.po.SysLoginLog;
import io.github.jiangbyte.light.portal.infrastructure.dao.audit.po.SysOperLog;
import io.github.jiangbyte.light.portal.infrastructure.dao.biz.user.BizUserMapper;
import io.github.jiangbyte.light.portal.infrastructure.dao.biz.user.po.BizUser;

import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 审计仓储实现：链式日志写入、外箱状态流转与操作人解析。
 */
@Repository
@RequiredArgsConstructor
public class AuditRepository implements IAuditRepository {

    private final SysLoginLogMapper loginLogMapper;
    private final SysOperLogMapper operLogMapper;
    private final SysAuditOutboxMapper outboxMapper;
    private final BizUserMapper bizUserMapper;

    @Override
    public String selectLastLoginRowHashForUpdate() {
        // 1. 事务内按 id 降序取链尾一行哈希；selectOne 多于一行会抛错
        List<SysLoginLog> loginRows =
                loginLogMapper
                        .selectPage(
                                new Page<>(1, 1, false),
                                new LambdaQueryWrapper<SysLoginLog>()
                                        .select(SysLoginLog::getRowHash)
                                        .orderByDesc(SysLoginLog::getId))
                        .getRecords();
        SysLoginLog row = loginRows == null || loginRows.isEmpty() ? null : loginRows.get(0);
        return row == null ? null : row.getRowHash();
    }

    @Override
    public void insertLoginLog(LoginLogEntity row) {
        loginLogMapper.insert(BeanUtil.toBean(row, SysLoginLog.class));
    }

    @Override
    public String selectLastOperRowHashForUpdate() {
        // 1. 事务内按 id 降序取链尾一行哈希；selectOne 多于一行会抛错
        List<SysOperLog> operRows =
                operLogMapper
                        .selectPage(
                                new Page<>(1, 1, false),
                                new LambdaQueryWrapper<SysOperLog>()
                                        .select(SysOperLog::getRowHash)
                                        .orderByDesc(SysOperLog::getId))
                        .getRecords();
        SysOperLog row = operRows == null || operRows.isEmpty() ? null : operRows.get(0);
        return row == null ? null : row.getRowHash();
    }

    @Override
    public void insertOperLog(OperLogEntity row) {
        operLogMapper.insert(BeanUtil.toBean(row, SysOperLog.class));
    }

    @Override
    public long enqueue(AuditOutboxEntity event) {
        SysAuditOutbox po = BeanUtil.toBean(event, SysAuditOutbox.class);
        outboxMapper.insert(po);
        return po.getId() == null ? 0L : po.getId();
    }

    @Override
    public void finishOutbox(
            long id, String result, String message, long latencyMs, LocalDateTime now) {
        outboxMapper.update(
                null,
                new LambdaUpdateWrapper<SysAuditOutbox>()
                        .eq(SysAuditOutbox::getId, id)
                        .eq(SysAuditOutbox::getStatus, AuditOutboxEntity.STATUS_PENDING)
                        .set(SysAuditOutbox::getFinalized, 1)
                        .set(SysAuditOutbox::getResult, result)
                        .set(SysAuditOutbox::getMessage, message)
                        .set(SysAuditOutbox::getLatencyMs, latencyMs)
                        .set(SysAuditOutbox::getNextRetryAt, now)
                        .set(SysAuditOutbox::getUpdatedAt, now));
    }

    @Override
    public AuditOutboxEntity findNextPending(LocalDateTime now, long finalizeWindowSeconds) {
        // 1. 乐观领取：先查一条候选，再由 markProcessing 按 id+锁态条件抢占；积压多条时不能用 selectOne
        List<SysAuditOutbox> candidates =
                outboxMapper
                        .selectPage(
                                new Page<>(1, 1, false),
                                new LambdaQueryWrapper<SysAuditOutbox>()
                                        .eq(SysAuditOutbox::getStatus, AuditOutboxEntity.STATUS_PENDING)
                                        .le(SysAuditOutbox::getNextRetryAt, now)
                                        .and(
                                                w ->
                                                        w.eq(SysAuditOutbox::getFinalized, 1)
                                                                .or()
                                                                .lt(
                                                                        SysAuditOutbox::getCreatedAt,
                                                                        now.minusSeconds(
                                                                                finalizeWindowSeconds)))
                                        .and(
                                                w ->
                                                        w.isNull(SysAuditOutbox::getLockedUntil)
                                                                .or()
                                                                .lt(SysAuditOutbox::getLockedUntil, now))
                                        .orderByAsc(SysAuditOutbox::getId))
                        .getRecords();
        SysAuditOutbox po = candidates == null || candidates.isEmpty() ? null : candidates.get(0);
        return po == null ? null : BeanUtil.toBean(po, AuditOutboxEntity.class);
    }

    @Override
    public boolean markProcessing(
            long id, int attempts, LocalDateTime lockedUntil, LocalDateTime now) {
        // 1. 按主键 + 待处理 + 租约条件更新，0 行表示被其它实例抢占，调用方重试
        int rows =
                outboxMapper.update(
                        null,
                        new LambdaUpdateWrapper<SysAuditOutbox>()
                                .eq(SysAuditOutbox::getId, id)
                                .eq(SysAuditOutbox::getStatus, AuditOutboxEntity.STATUS_PENDING)
                                .and(
                                        w ->
                                                w.isNull(SysAuditOutbox::getLockedUntil)
                                                        .or()
                                                        .lt(SysAuditOutbox::getLockedUntil, now))
                                .set(SysAuditOutbox::getAttempts, attempts)
                                .set(SysAuditOutbox::getLockedUntil, lockedUntil)
                                .set(SysAuditOutbox::getStatus, AuditOutboxEntity.STATUS_PROCESSING)
                                .set(SysAuditOutbox::getUpdatedAt, now));
        return rows > 0;
    }

    @Override
    public void markRetry(
            long id,
            boolean giveUp,
            String lastError,
            LocalDateTime nextRetryAt,
            LocalDateTime now) {
        LambdaUpdateWrapper<SysAuditOutbox> update =
                new LambdaUpdateWrapper<SysAuditOutbox>()
                        .eq(SysAuditOutbox::getId, id)
                        .set(SysAuditOutbox::getLockedUntil, null)
                        .set(SysAuditOutbox::getLastError, lastError)
                        .set(SysAuditOutbox::getUpdatedAt, now);
        if (giveUp) {
            update.set(SysAuditOutbox::getStatus, AuditOutboxEntity.STATUS_FAILED);
        } else {
            update.set(SysAuditOutbox::getStatus, AuditOutboxEntity.STATUS_PENDING)
                    .set(SysAuditOutbox::getNextRetryAt, nextRetryAt);
        }
        outboxMapper.update(null, update);
    }

    @Override
    public void deleteOutbox(long id) {
        outboxMapper.deleteById(id);
    }

    @Override
    public String findUsername(long userId) {
        if (userId <= 0) {
            return "";
        }
        BizUser user =
                bizUserMapper.selectOne(
                        new LambdaQueryWrapper<BizUser>()
                                .select(BizUser::getUsername)
                                .eq(BizUser::getId, userId));
        return user == null || user.getUsername() == null ? "" : user.getUsername();
    }
}
