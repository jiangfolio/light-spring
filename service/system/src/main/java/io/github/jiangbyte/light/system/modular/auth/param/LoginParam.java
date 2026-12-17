package io.github.jiangbyte.light.system.modular.auth.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录入参（账密或邮箱验证码二选一）。
 */
@Data
public class LoginParam {
    /**
     * password | email_otp，默认 password
     */
    private String loginType;

    private String username;
    private String password;
    private String email;
    private String otpCode;

    /**
     * email | sms，默认 email
     */
    private String channel;

    private String captchaId;
    private String captchaCode;
}
