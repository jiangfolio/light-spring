package io.github.jiangbyte.light.system.modular.auth.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 绑定邮箱-确认入参。
 */
@Data
public class BindEmailConfirmParam {
    @NotBlank(message = "邮箱不能为空")
    private String email;

    @NotBlank(message = "请输入验证码")
    private String otpCode;

    private String channel;
}
