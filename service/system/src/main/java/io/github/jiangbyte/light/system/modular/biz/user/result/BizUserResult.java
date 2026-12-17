package io.github.jiangbyte.light.system.modular.biz.user.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 门户用户行。
 */
@Data
public class BizUserResult {
    private Long id;
    private String username;
    private String nickname;
    private Integer status;
    private Integer failCount;
    private LocalDateTime lockedUntil;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
