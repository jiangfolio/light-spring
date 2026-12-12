package io.github.jiangbyte.light.system.modular.audit.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 操作日志行。
 */
@Data
public class AuditOperItem {
    private String id;
    private String userId;
    private String username;
    private String module;
    private String action;
    private String method;
    private String path;
    private String reqBody;
    private String ip;
    private String latencyMs;
    private String result;
    private String resultName;
    private String message;
    private LocalDateTime createdAt;
}
