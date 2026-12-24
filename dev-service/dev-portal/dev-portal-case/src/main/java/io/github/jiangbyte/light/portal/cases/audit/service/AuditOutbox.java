package io.github.jiangbyte.light.portal.cases.audit.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.portal.domain.audit.adapter.repository.IAuditRepository;
import io.github.jiangbyte.light.portal.domain.audit.model.entity.AuditOutboxEntity;
import io.github.jiangbyte.light.portal.domain.audit.model.entity.OperLogEntity;
import io.github.jiangbyte.light.portal.domain.audit.service.IAuditService;

import java.time.LocalDateTime;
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
 * <p>低风险普通写（file/shortcut 等）入外箱异步落库，安全相关审计同步；多实例以 FOR UPDATE SKIP LOCKED 安全领取，失败指数退避重试。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuditOutbox {

    private static final long CLAIM_LEASE_SECONDS = 30;
    private static final long FINALIZE_WINDOW_SECONDS = 120;

    private final IAuditRepository repository;
    private final IAuditService domain;
    private final AuditOperLogWriter auditOperLogWriter;
    private final PlatformTransactionManager transactionManager;
    private final AtomicBoolean running = new AtomicBoolean(false);

    /**
     * 仅 notice/file/shortcut 走异步（剥掉 api 与 vN 版本段后首段判定）。
     */
    public static boolean shouldAsync(String path) {
        return IAuditService.shouldAsync(path);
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
            AuditOutboxEntity event = new AuditOutboxEntity();
            event.setUserId(userId);
            event.setUsername(StrUtil.blankToDefault(username, ""));
            event.setModule(StrUtil.blankToDefault(module, ""));
            event.setAction(StrUtil.blankToDefault(action, ""));
            event.setMethod(StrUtil.blankToDefault(method, ""));
            event.setPath(StrUtil.blankToDefault(path, ""));
            event.setReqBody(domain.truncate(reqBody, IAuditService.REQ_BODY_MAX));
            event.setIp(StrUtil.blankToDefault(ip, ""));
            event.setFinalized(0);
            event.setStatus(AuditOutboxEntity.STATUS_PENDING);
            event.setAttempts(0);
            event.setNextRetryAt(now);
            event.setCreatedAt(now);
            event.setUpdatedAt(now);
            return repository.enqueue(event);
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
            LocalDateTime now = LocalDateTime.now();
            repository.finishOutbox(
                    id,
                    StrUtil.blankToDefault(result, ""),
                    domain.truncate(message, IAuditService.OUTBOX_MESSAGE_MAX),
                    latencyMs,
                    now);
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
        AuditOutboxEntity event;
        try {
            TransactionTemplate tx = new TransactionTemplate(transactionManager);
            event =
                    tx.execute(
                            status -> {
                                LocalDateTime now = LocalDateTime.now();
                                AuditOutboxEntity e =
                                        repository.findNextPending(now, FINALIZE_WINDOW_SECONDS);
                                if (e == null) {
                                    return null;
                                }
                                int attempts = (e.getAttempts() == null ? 0 : e.getAttempts()) + 1;
                                LocalDateTime lockedUntil = now.plusSeconds(CLAIM_LEASE_SECONDS);
                                if (!repository.markProcessing(
                                        e.getId(), attempts, lockedUntil, now)) {
                                    return null;
                                }
                                e.setAttempts(attempts);
                                e.setLockedUntil(lockedUntil);
                                e.setStatus(AuditOutboxEntity.STATUS_PROCESSING);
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
            OperLogEntity row = new OperLogEntity();
            BeanUtil.copyProperties(
                    event, row, "id", "result", "latencyMs", "createdAt", "rowHash", "prevHash");
            row.setLatencyMs(event.getLatencyMs() == null ? 0 : event.getLatencyMs().intValue());
            row.setResult(result);
            row.setMessage(message);
            row.setCreatedAt(LocalDateTime.now());
            auditOperLogWriter.write(row);
            repository.deleteOutbox(event.getId());
        } catch (Exception ex) {
            retry(event, ex);
        }
        return true;
    }

    private void retry(AuditOutboxEntity event, Exception ex) {
        long delay = domain.retryDelaySeconds(event.getAttempts());
        boolean giveUp = event.getAttempts() >= IAuditService.MAX_ATTEMPTS;
        if (giveUp) {
            log.error(
                    "门户操作审计外箱 {} 重试 {} 次仍失败: {}",
                    event.getId(),
                    event.getAttempts(),
                    ex.getMessage());
        }
        try {
            LocalDateTime now = LocalDateTime.now();
            repository.markRetry(
                    event.getId(),
                    giveUp,
                    domain.truncate(ex.getMessage(), IAuditService.OUTBOX_ERROR_MAX),
                    now.plusSeconds(delay),
                    now);
        } catch (Exception retryEx) {
            log.error("更新门户操作审计外箱重试状态失败 id={}", event.getId(), retryEx);
        }
    }
}
