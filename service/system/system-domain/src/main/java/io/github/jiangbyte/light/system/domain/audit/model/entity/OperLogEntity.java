package io.github.jiangbyte.light.system.domain.audit.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 操作审计领域实体（无持久化注解）。
 */
@Data
public class OperLogEntity {
    private Long id;
    private Long userId;
    private String username;
    private String module;
    private String action;
    private String method;
    private String path;
    private String reqBody;
    private String ip;
    private Integer latencyMs;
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
