package io.github.jiangbyte.light.system.modular.biz.user.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 门户用户行。
 */
@Data
public class BizUserItem {
    private String id;
    private String username;
    private String nickname;
    private String status;
    private String failCount;
    private LocalDateTime lockedUntil;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
