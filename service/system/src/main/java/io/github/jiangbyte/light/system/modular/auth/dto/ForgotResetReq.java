package io.github.jiangbyte.light.system.modular.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 忘记密码-重置入参。
 */
@Data
public class ForgotResetReq {
    @NotBlank(message = "重置令牌不能为空")
    private String token;

    @NotBlank(message = "请输入新密码")
    private String newPassword;
}
