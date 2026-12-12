package io.github.jiangbyte.light.portal.domain.profile.model.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 个人中心领域实体（仅保留门户个人中心所需字段）。
 */
@Data
public class ProfileEntity {
    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String email;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
