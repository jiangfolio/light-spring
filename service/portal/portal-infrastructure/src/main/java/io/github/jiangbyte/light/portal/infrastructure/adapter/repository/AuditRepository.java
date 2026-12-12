package io.github.jiangbyte.light.portal.infrastructure.adapter.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import io.github.jiangbyte.light.portal.domain.audit.adapter.repository.IAuditRepository;
import io.github.jiangbyte.light.portal.domain.audit.model.entity.AuditOutboxEntity;
import io.github.jiangbyte.light.portal.domain.audit.model.entity.LoginLogEntity;
import io.github.jiangbyte.light.portal.domain.audit.model.entity.OperLogEntity;
import io.github.jiangbyte.light.portal.infrastructure.convert.AuditPoConvert;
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
    private final AuditPoConvert convert;

    @Override
    public String selectLastLoginRowHashForUpdate() {
        List<SysLoginLog> rows =
                loginLogMapper.selectList(
                        new LambdaQueryWrapper<SysLoginLog>()
                                .select(SysLoginLog::getRowHash)
                                .orderByDesc(SysLoginLog::getId)
                                .last("LIMIT 1 FOR UPDATE"));
        return rows.isEmpty() ? null : rows.get(0).getRowHash();
    }

    @Override
    public void insertLoginLog(LoginLogEntity row) {
        loginLogMapper.insert(convert.toPo(row));
    }

    @Override
    public String selectLastOperRowHashForUpdate() {
        List<SysOperLog> rows =
                operLogMapper.selectList(
                        new LambdaQueryWrapper<SysOperLog>()
                                .select(SysOperLog::getRowHash)
                                .orderByDesc(SysOperLog::getId)
                                .last("LIMIT 1 FOR UPDATE"));
        return rows.isEmpty() ? null : rows.get(0).getRowHash();
    }

    @Override
    public void insertOperLog(OperLogEntity row) {
        operLogMapper.insert(convert.toPo(row));
    }

    @Override
    public long enqueue(AuditOutboxEntity event) {
        SysAuditOutbox po = convert.toPo(event);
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
        SysAuditOutbox po =
                outboxMapper.selectOne(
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
                                .orderByAsc(SysAuditOutbox::getId)
                                .last("LIMIT 1 FOR UPDATE SKIP LOCKED"));
        return po == null ? null : convert.toEntity(po);
    }

    @Override
    public void markProcessing(
            long id, int attempts, LocalDateTime lockedUntil, LocalDateTime now) {
        outboxMapper.update(
                null,
                new LambdaUpdateWrapper<SysAuditOutbox>()
                        .eq(SysAuditOutbox::getId, id)
                        .set(SysAuditOutbox::getAttempts, attempts)
                        .set(SysAuditOutbox::getLockedUntil, lockedUntil)
                        .set(SysAuditOutbox::getStatus, AuditOutboxEntity.STATUS_PROCESSING)
                        .set(SysAuditOutbox::getUpdatedAt, now));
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
