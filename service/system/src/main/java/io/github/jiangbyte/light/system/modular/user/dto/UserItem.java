package io.github.jiangbyte.light.system.modular.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 用户行。
 */
@Data
public class UserItem {
    private String id;
    private String orgId;
    private String username;
    private String nickname;
    private String avatar;
    private String status;
    private String failCount;
    private LocalDateTime lockedUntil;
    private List<String> roleIds;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
