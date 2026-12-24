package io.github.jiangbyte.light.system.infrastructure.support;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.system.infrastructure.dao.audit.po.SysAuditOutbox;
import io.github.jiangbyte.light.system.infrastructure.dao.audit.SysAuditOutboxMapper;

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
 * 操作审计异步外箱。
 *
 * <p>仅低风险普通写（notice/file/shortcut）入外箱异步落库，安全相关审计保持同步；多实例以乐观条件更新抢占候选事件，失败指数退避重试，超次数置失败。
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
    private final AuditSupport auditSupport;
    private final PlatformTransactionManager transactionManager;
    private final AtomicBoolean running = new AtomicBoolean(false);

    /**
     * 仅 notice/file/shortcut 走异步；剥掉 api 与 vN 版本段后首段判定。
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
     * 入队：请求开始前写入待处理事件；失败返回 0（降级为同步）。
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
            log.error("入队操作审计外箱失败 path={}", path, ex);
            return 0L;
        }
    }

    /**
     * 回填结果：仅当仍为待处理时更新。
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
            log.error("回填操作审计外箱失败 id={}", id, ex);
        }
    }

    /**
     * 后台封链：每 500ms 领取并落库一批事件。
     */
    @Scheduled(fixedDelay = 500)
    public void worker() {
        // 防止慢落库时任务重入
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
            log.error("操作审计外箱 worker 异常", ex);
        } finally {
            running.set(false);
        }
    }

    /**
     * 领取一条事件并在事务外落库；返回是否处理了事件。
     */
    private boolean processOne() {
        SysAuditOutbox event;
        try {
            TransactionTemplate tx = new TransactionTemplate(transactionManager);
            event =
                    tx.execute(
                            status -> {
                                LocalDateTime now = LocalDateTime.now();
                                // 1. 查一条待处理候选；积压多条时不能用 selectOne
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
                                int attempts =
                                        (e.getAttempts() == null ? 0 : e.getAttempts()) + 1;
                                // 2. 乐观抢占：主键 + 待处理 + 租约条件，0 行则其它实例已领取
                                int claimed =
                                        outboxMapper.update(
                                                null,
                                                new LambdaUpdateWrapper<SysAuditOutbox>()
                                                        .eq(SysAuditOutbox::getId, e.getId())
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
                                                        .set(SysAuditOutbox::getAttempts, attempts)
                                                        .set(
                                                                SysAuditOutbox::getLockedUntil,
                                                                now.plusSeconds(CLAIM_LEASE_SECONDS))
                                                        .set(SysAuditOutbox::getStatus, STATUS_PROCESSING)
                                                        .set(SysAuditOutbox::getUpdatedAt, now));
                                if (claimed == 0) {
                                    return null;
                                }
                                e.setAttempts(attempts);
                                return e;
                            });
        } catch (Exception ex) {
            log.error("领取操作审计外箱失败", ex);
            return false;
        }
        if (event == null) {
            return false;
        }
        // 未回填结果视为未完成审计
        boolean finalized = event.getFinalized() != null && event.getFinalized() == 1;
        String result = finalized ? StrUtil.blankToDefault(event.getResult(), "success") : "fail";
        String message = finalized ? StrUtil.blankToDefault(event.getMessage(), "") : "请求结果未回填，按未完成审计";
        try {
            auditSupport.writeOperLog(
                    event.getUserId() == null ? 0L : event.getUserId(),
                    event.getUsername(),
                    event.getModule(),
                    event.getAction(),
                    event.getMethod(),
                    event.getPath(),
                    event.getReqBody(),
                    event.getLatencyMs() == null ? 0L : event.getLatencyMs(),
                    result,
                    message);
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
            log.error("操作审计外箱 {} 重试 {} 次仍失败: {}", event.getId(), event.getAttempts(), ex.getMessage());
        } else {
            update
                    .set(SysAuditOutbox::getStatus, STATUS_PENDING)
                    .set(SysAuditOutbox::getNextRetryAt, LocalDateTime.now().plusSeconds(delay));
        }
        try {
            outboxMapper.update(null, update);
        } catch (Exception retryEx) {
            log.error("更新操作审计外箱重试状态失败 id={}", event.getId(), retryEx);
        }
    }
}
