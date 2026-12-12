package io.github.jiangbyte.light.system.modular.audit.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 登录日志行。
 */
@Data
public class AuditLoginItem {
    private String id;
    private String userId;
    private String username;
    private String ip;
    private String userAgent;
    private String result;
    private String resultName;
    private String message;
    private LocalDateTime createdAt;
}
