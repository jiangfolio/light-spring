package io.github.jiangbyte.light.system.modular.user.result;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 用户行。
 */
@Data
public class UserResult {
    private Long id;
    private Long orgId;
    private String username;
    private String nickname;
    private String avatar;
    private Integer status;
    private Integer failCount;
    private LocalDateTime lockedUntil;
    private List<Long> roleIds;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
