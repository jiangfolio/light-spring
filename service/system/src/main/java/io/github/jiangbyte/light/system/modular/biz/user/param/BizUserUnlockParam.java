package io.github.jiangbyte.light.system.modular.biz.user.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 门户用户解锁入参。
 */
@Data
public class BizUserUnlockParam {
    @NotNull(message = "id 不能为空")
    private Long id;
}
