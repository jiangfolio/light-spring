package io.github.jiangbyte.light.system.modular.audit.result;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 操作日志行。
 */
@Data
public class AuditOperResult {
    private Long id;
    private Long userId;
    private String username;
    private String module;
    private String action;
    private String method;
    private String path;
    private String reqBody;
    private String ip;
    private String latencyMs;
    private Integer result;
    private String resultName;
    private String message;
    private LocalDateTime createdAt;
}
