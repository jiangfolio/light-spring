package io.github.jiangbyte.light.system.domain.auth.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 认证用户领域实体（无持久化注解）：仅承载认证流程所需的 sys_user 字段快照。
 */
@Data
public class AuthUserEntity {
    private Long id;
    private Long orgId;
    private String username;
    private String passwordHash;
    private String nickname;
    private String avatar;
    private String email;
    private Integer status;
    private Integer failCount;
    private LocalDateTime lockedUntil;
    private LocalDateTime passwordChangedAt;
    private Integer mustChangePassword;

    /**
     * 认证代际：改密/停用递增，中间件比对会话快照吊销旧 token。
     */
    private Long authVersion;

    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
