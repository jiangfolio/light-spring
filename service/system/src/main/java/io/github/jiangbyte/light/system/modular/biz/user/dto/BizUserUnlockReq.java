package io.github.jiangbyte.light.system.modular.biz.user.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 门户用户解锁入参。
 */
@Data
public class BizUserUnlockReq {
    @NotBlank(message = "id 不能为空")
    private String id;
}
