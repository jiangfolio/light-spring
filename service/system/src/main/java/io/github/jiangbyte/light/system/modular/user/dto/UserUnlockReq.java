package io.github.jiangbyte.light.system.modular.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 用户解锁入参。
 */
@Data
public class UserUnlockReq {
    @NotBlank(message = "id 不能为空")
    private String id;
}
