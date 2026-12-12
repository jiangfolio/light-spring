package io.github.jiangbyte.light.system.domain.biz.user.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 门户用户领域实体（无持久化注解）。
 */
@Data
public class BizUserEntity {
    private Long id;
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
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
