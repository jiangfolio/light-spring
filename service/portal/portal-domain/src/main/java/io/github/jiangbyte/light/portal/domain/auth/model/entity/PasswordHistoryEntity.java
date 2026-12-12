package io.github.jiangbyte.light.portal.domain.auth.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 密码历史领域实体（无持久化注解）：用于禁止复用近期密码。
 */
@Data
public class PasswordHistoryEntity {
    private Long id;
    private Long userId;
    private String passwordHash;
    private LocalDateTime createdAt;
}
