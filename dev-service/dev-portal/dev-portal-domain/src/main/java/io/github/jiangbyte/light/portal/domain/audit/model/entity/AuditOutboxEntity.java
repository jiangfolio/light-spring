package io.github.jiangbyte.light.portal.domain.audit.model.entity;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 操作审计异步外箱事件领域实体（与 system 共用 sys_audit_outbox 表）。
 */
@Data
@Schema(description = "操作审计异步外箱事件领域实体（与 system 共用 sys_audit_outbox 表）")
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

    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    @Schema(description = "用户 ID；JSON 为数字字符串")
    private Long userId;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "module")
    private String module;
    @Schema(description = "action")
    private String action;
    @Schema(description = "method")
    private String method;
    @Schema(description = "path")
    private String path;
    @Schema(description = "reqBody")
    private String reqBody;
    @Schema(description = "ip")
    private String ip;
    @Schema(description = "latencyMs；JSON 为数字字符串")
    private Long latencyMs;
    @Schema(description = "result")
    private String result;
    @Schema(description = "提示信息")
    private String message;
    @Schema(description = "finalized；JSON 为数字字符串")
    private Integer finalized;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
    @Schema(description = "attempts；JSON 为数字字符串")
    private Integer attempts;
    @Schema(description = "nextRetryAt")
    private LocalDateTime nextRetryAt;
    @Schema(description = "lockedUntil")
    private LocalDateTime lockedUntil;
    @Schema(description = "lastError")
    private String lastError;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    /** 逻辑删除标记：0未删除 1已删除。当前未启用逻辑删除，删除仍为物理删除。 */
    @Schema(description = "逻辑删除标记：0未删除 1已删除；JSON 为数字字符串")
    private Integer deleted;
}
