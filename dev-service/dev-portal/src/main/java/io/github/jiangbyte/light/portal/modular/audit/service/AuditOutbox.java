package io.github.jiangbyte.light.portal.modular.audit.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.portal.modular.audit.entity.SysAuditOutbox;
import io.github.jiangbyte.light.portal.modular.audit.entity.SysOperLog;
import io.github.jiangbyte.light.portal.modular.audit.mapper.SysAuditOutboxMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 门户操作审计异步外箱（与 system 同表、同规则）。
 *
 * <p>低风险普通写（file/shortcut 等）入外箱异步落库，安全相关审计同步；多实例以乐观条件更新领取，失败指数退避重试。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuditOutbox {

    private static final int STATUS_PENDING = 0;
    private static final int STATUS_PROCESSING = 1;
    private static final int STATUS_FAILED = 2;
    private static final int MAX_ATTEMPTS = 10;
    private static final long CLAIM_LEASE_SECONDS = 30;
    private static final long FINALIZE_WINDOW_SECONDS = 120;

    private final SysAuditOutboxMapper outboxMapper;
    private final AuditOperLogWriter auditOperLogWriter;
    private final PlatformTransactionManager transactionManager;
    private final AtomicBoolean running = new AtomicBoolean(false);

    /**
     * 仅 notice/file/shortcut 走异步（剥掉 api 与 vN 版本段后首段判定）。
     */
    public static boolean shouldAsync(String path) {
        if (path == null) {
            return false;
        }
        for (String p : path.split("/")) {
            if (p.isEmpty() || "api".equals(p)) {
                continue;
            }
            if (p.length() >= 2 && p.charAt(0) == 'v' && p.chars().skip(1).allMatch(Character::isDigit)) {
                continue;
            }
            return switch (p) {
                case "notice", "file", "shortcut" -> true;
                default -> false;
            };
        }
        return false;
    }

    /**
     * 入队待处理事件；失败返回 0（调用方降级同步）。
     */
    public long begin(
            long userId,
            String username,
            String module,
            String action,
            String method,
            String path,
            String reqBody,
            String ip) {
        try {
            LocalDateTime now = LocalDateTime.now();
            SysAuditOutbox event = new SysAuditOutbox();
            event.setUserId(userId);
            event.setUsername(StrUtil.blankToDefault(username, ""));
            event.setModule(StrUtil.blankToDefault(module, ""));
            event.setAction(StrUtil.blankToDefault(action, ""));
            event.setMethod(StrUtil.blankToDefault(method, ""));
            event.setPath(StrUtil.blankToDefault(path, ""));
            event.setReqBody(StrUtil.maxLength(StrUtil.blankToDefault(reqBody, ""), 2000));
            event.setIp(StrUtil.blankToDefault(ip, ""));
            event.setFinalized(0);
            event.setStatus(STATUS_PENDING);
            event.setAttempts(0);
            event.setNextRetryAt(now);
            event.setCreatedAt(now);
            event.setUpdatedAt(now);
            outboxMapper.insert(event);
            return event.getId() == null ? 0L : event.getId();
        } catch (Exception ex) {
            log.error("入队门户操作审计外箱失败 path={}", path, ex);
            return 0L;
        }
    }

    /**
     * 回填结果（仅待处理时）。
     */
    public void finish(long id, String result, String message, long latencyMs) {
        if (id == 0) {
            return;
        }
        try {
            outboxMapper.update(
                    null,
                    new LambdaUpdateWrapper<SysAuditOutbox>()
                            .eq(SysAuditOutbox::getId, id)
                            .eq(SysAuditOutbox::getStatus, STATUS_PENDING)
                            .set(SysAuditOutbox::getFinalized, 1)
                            .set(SysAuditOutbox::getResult, StrUtil.blankToDefault(result, ""))
                            .set(
                                    SysAuditOutbox::getMessage,
                                    StrUtil.maxLength(StrUtil.blankToDefault(message, ""), 500))
                            .set(SysAuditOutbox::getLatencyMs, latencyMs)
                            .set(SysAuditOutbox::getNextRetryAt, LocalDateTime.now())
                            .set(SysAuditOutbox::getUpdatedAt, LocalDateTime.now()));
        } catch (Exception ex) {
            log.error("回填门户操作审计外箱失败 id={}", id, ex);
        }
    }

    /**
     * 后台封链：每 500ms 领取并落库一批。
     */
    @Scheduled(fixedDelay = 500)
    public void worker() {
        if (!running.compareAndSet(false, true)) {
            return;
        }
        try {
            for (int i = 0; i < 50; i++) {
                if (!processOne()) {
                    break;
                }
            }
        } catch (Exception ex) {
            log.error("门户操作审计外箱 worker 异常", ex);
        } finally {
            running.set(false);
        }
    }

    private boolean processOne() {
        SysAuditOutbox event;
        try {
            TransactionTemplate tx = new TransactionTemplate(transactionManager);
            event =
                    tx.execute(
                            status -> {
                                LocalDateTime now = LocalDateTime.now();
                                // 1. 按 id 升序取一条候选；积压多条时不能用 selectOne
                                List<SysAuditOutbox> candidates =
                                        outboxMapper
                                                .selectPage(
                                                        new Page<>(1, 1, false),
                                                        new LambdaQueryWrapper<SysAuditOutbox>()
                                                                .eq(SysAuditOutbox::getStatus, STATUS_PENDING)
                                                                .le(SysAuditOutbox::getNextRetryAt, now)
                                                                .and(
                                                                        w ->
                                                                                w.eq(SysAuditOutbox::getFinalized, 1)
                                                                                        .or()
                                                                                        .lt(
                                                                                                SysAuditOutbox::getCreatedAt,
                                                                                                now.minusSeconds(
                                                                                                        FINALIZE_WINDOW_SECONDS)))
                                                                .and(
                                                                        w ->
                                                                                w.isNull(SysAuditOutbox::getLockedUntil)
                                                                                        .or()
                                                                                        .lt(
                                                                                                SysAuditOutbox::getLockedUntil,
                                                                                                now))
                                                                .orderByAsc(SysAuditOutbox::getId))
                                                .getRecords();
                                SysAuditOutbox e =
                                        candidates == null || candidates.isEmpty()
                                                ? null
                                                : candidates.get(0);
                                if (e == null) {
                                    return null;
                                }
                                // 2. 条件更新抢占：仅当仍未被他人加锁时写入租约与处理中状态
                                int nextAttempts = (e.getAttempts() == null ? 0 : e.getAttempts()) + 1;
                                int claimed =
                                        outboxMapper.update(
                                                null,
                                                new LambdaUpdateWrapper<SysAuditOutbox>()
                                                        .eq(SysAuditOutbox::getId, e.getId())
                                                        .eq(SysAuditOutbox::getStatus, STATUS_PENDING)
                                                        .and(
                                                                w ->
                                                                        w.isNull(SysAuditOutbox::getLockedUntil)
                                                                                .or()
                                                                                .lt(SysAuditOutbox::getLockedUntil, now))
                                                        .set(SysAuditOutbox::getAttempts, nextAttempts)
                                                        .set(
                                                                SysAuditOutbox::getLockedUntil,
                                                                now.plusSeconds(CLAIM_LEASE_SECONDS))
                                                        .set(SysAuditOutbox::getStatus, STATUS_PROCESSING)
                                                        .set(SysAuditOutbox::getUpdatedAt, now));
                                // 3. 更新行数为 0 表示并发争抢失败，由 worker 下一轮重试
                                if (claimed == 0) {
                                    return null;
                                }
                                e.setAttempts(nextAttempts);
                                return e;
                            });
        } catch (Exception ex) {
            log.error("领取门户操作审计外箱失败", ex);
            return false;
        }
        if (event == null) {
            return false;
        }
        boolean finalized = event.getFinalized() != null && event.getFinalized() == 1;
        String result = finalized ? StrUtil.blankToDefault(event.getResult(), "success") : "fail";
        String message = finalized ? StrUtil.blankToDefault(event.getMessage(), "") : "请求结果未回填，按未完成审计";
        try {
            SysOperLog row = operLogFromOutbox(event);
            row.setLatencyMs(event.getLatencyMs() == null ? 0 : event.getLatencyMs().intValue());
            row.setResult(result);
            row.setMessage(message);
            row.setCreatedAt(LocalDateTime.now());
            auditOperLogWriter.write(row);
            outboxMapper.deleteById(event.getId());
        } catch (Exception ex) {
            retry(event, ex);
        }
        return true;
    }

    private void retry(SysAuditOutbox event, Exception ex) {
        long delay = Math.min(1L << Math.min(Math.max(event.getAttempts() - 1, 0), 8), 300L);
        LambdaUpdateWrapper<SysAuditOutbox> update =
                new LambdaUpdateWrapper<SysAuditOutbox>()
                        .eq(SysAuditOutbox::getId, event.getId())
                        .set(SysAuditOutbox::getLockedUntil, null)
                        .set(
                                SysAuditOutbox::getLastError,
                                StrUtil.maxLength(StrUtil.blankToDefault(ex.getMessage(), ""), 512))
                        .set(SysAuditOutbox::getUpdatedAt, LocalDateTime.now());
        if (event.getAttempts() >= MAX_ATTEMPTS) {
            update.set(SysAuditOutbox::getStatus, STATUS_FAILED);
            log.error("门户操作审计外箱 {} 重试 {} 次仍失败: {}", event.getId(), event.getAttempts(), ex.getMessage());
        } else {
            update
                    .set(SysAuditOutbox::getStatus, STATUS_PENDING)
                    .set(SysAuditOutbox::getNextRetryAt, LocalDateTime.now().plusSeconds(delay));
        }
        try {
            outboxMapper.update(null, update);
        } catch (Exception retryEx) {
            log.error("更新门户操作审计外箱重试状态失败 id={}", event.getId(), retryEx);
        }
    }

    /**
     * 外箱事件 → 操作审计行（仅来源字段；结果/耗时由调用方补齐）。
     */
    private SysOperLog operLogFromOutbox(SysAuditOutbox event) {
        SysOperLog row = new SysOperLog();
        row.setUserId(event.getUserId());
        row.setUsername(event.getUsername());
        row.setModule(event.getModule());
        row.setAction(event.getAction());
        row.setMethod(event.getMethod());
        row.setPath(event.getPath());
        row.setReqBody(event.getReqBody());
        row.setIp(event.getIp());
        return row;
    }
}
