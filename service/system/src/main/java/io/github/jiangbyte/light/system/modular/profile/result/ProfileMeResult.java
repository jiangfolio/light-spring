package io.github.jiangbyte.light.system.modular.profile.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 当前用户信息响应。
 */
@Data
public class ProfileMeResult {
    private Long id;
    private Long orgId;
    private String orgName;
    private String username;
    private String nickname;
    private String avatar;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
