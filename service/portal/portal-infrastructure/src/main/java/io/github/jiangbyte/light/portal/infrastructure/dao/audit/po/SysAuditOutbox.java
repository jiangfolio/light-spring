package io.github.jiangbyte.light.portal.infrastructure.dao.audit.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 操作审计异步外箱事件（与 system 共用 sys_audit_outbox 表）。
 */
@Data
@TableName("sys_audit_outbox")
public class SysAuditOutbox {
    @TableId(type = IdType.AUTO)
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
