package io.github.jiangbyte.light.portal.domain.audit.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 操作审计异步外箱事件领域实体（与 system 共用 sys_audit_outbox 表）。
 */
@Data
public class AuditOutboxEntity {

    /**
     * 待处理
     */
    public static final int STATUS_PENDING = 0;

    /**
     * 处理中
     */
    public static final int STATUS_PROCESSING = 1;

    /**
     * 终态失败
     */
    public static final int STATUS_FAILED = 2;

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
    private Integer finalized;
    private Integer status;
    private Integer attempts;
    private LocalDateTime nextRetryAt;
    private LocalDateTime lockedUntil;
    private String lastError;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
