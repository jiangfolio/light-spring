package io.github.jiangbyte.light.system.modular.auth.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录入参（账密或邮箱验证码二选一）。
 */
@Data
@Schema(description = "登录入参（账密或邮箱验证码二选一）")
public class LoginParam {
    /**
     * password | email_otp，默认 password
     */
    @Schema(description = "password | email_otp，默认 password")
    private String loginType;

    @Schema(description = "用户名")
    private String username;
    @Schema(description = "密码")
    private String password;
    @Schema(description = "邮箱")
    private String email;
    @Schema(description = "otpCode")
    private String otpCode;

    /**
     * email | sms，默认 email
     */
    @Schema(description = "email | sms，默认 email")
    private String channel;

    @Schema(description = "captchaId")
    private String captchaId;
    @Schema(description = "captchaCode")
    private String captchaCode;
}
