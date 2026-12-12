package io.github.jiangbyte.light.portal.domain.audit.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 登录审计日志领域实体（sys_login_log，SM3 链式哈希）。
 */
@Data
public class LoginLogEntity {
    private Long id;
    private Long userId;
    private String username;
    private String ip;
    private String userAgent;
    private String result;
    private String message;
    private String prevHash;
    private String rowHash;

    /**
     * 哈希算法版本：0/1=旧「|」拼接，2=长度前缀（对齐 gozero HashVersionLengthPrefixed）。
     */
    private Integer hashVersion;

    private LocalDateTime createdAt;
}
