package io.github.jiangbyte.light.system.modular.auth.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 绑定邮箱-发送验证码入参。
 */
@Data
public class BindEmailSendParam {
    @NotBlank(message = "邮箱不能为空")
    private String email;

    @NotBlank(message = "验证码不能为空")
    private String captchaId;

    @NotBlank(message = "验证码不能为空")
    private String captchaCode;

    private String channel;
}
