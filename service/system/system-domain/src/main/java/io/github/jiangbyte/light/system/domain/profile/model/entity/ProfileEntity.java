package io.github.jiangbyte.light.system.domain.profile.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 个人中心领域实体（无持久化注解）。
 *
 * <p>profile 上下文自有读模型：基于用户数据，额外携带组织名，避免直接依赖其他上下文的实体。
 */
@Data
public class ProfileEntity {
    private Long id;
    private Long orgId;
    private String orgName;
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
    private Long authVersion;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
