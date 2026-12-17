package io.github.jiangbyte.light.system.modular.audit.result;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 登录日志行。
 */
@Data
public class AuditLoginResult {
    private Long id;
    private Long userId;
    private String username;
    private String ip;
    private String userAgent;
    private Integer result;
    private String resultName;
    private String message;
    private LocalDateTime createdAt;
}
