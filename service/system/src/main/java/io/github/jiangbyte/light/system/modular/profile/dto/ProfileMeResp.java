package io.github.jiangbyte.light.system.modular.profile.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 当前用户信息响应。
 */
@Data
public class ProfileMeResp {
    private String id;
    private String orgId;
    private String orgName;
    private String username;
    private String nickname;
    private String avatar;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
