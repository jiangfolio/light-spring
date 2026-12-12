package io.github.jiangbyte.light.system.domain.audit.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 操作审计异步外箱领域实体（无持久化注解，对齐 gozero sys_audit_outbox）。
 */
@Data
public class AuditOutboxEntity {
    private Long id;
    private Long userId;
    private String username;
    private String module;
    private String action;
    private String method;
    private String path;
    private String reqBody;
    private String ip;
    private Long latencyMs;
    private String result;
    private String message;

    /**
     * 是否已回填结果（0/1）。
     */
    private Integer finalized;

    /**
     * 0 待处理 / 1 处理中 / 2 失败。
     */
    private Integer status;

    private Integer attempts;
    private LocalDateTime nextRetryAt;
    private LocalDateTime lockedUntil;
    private String lastError;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
