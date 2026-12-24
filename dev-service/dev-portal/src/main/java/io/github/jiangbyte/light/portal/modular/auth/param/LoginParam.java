package io.github.jiangbyte.light.portal.modular.auth.param;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录入参：账密 / 邮箱验证码两种方式，按 login_type 分发。
 */
@Data
@Schema(description = "登录入参：账密 / 邮箱验证码两种方式，按 login_type 分发")
public class LoginParam {

    /**
     * 登录方式：password（默认）| email_otp
     */
    @Schema(description = "登录方式：password（默认）| email_otp")
    private String loginType;

    /**
     * 用户名（账密登录）
     */
    @Schema(description = "用户名（账密登录）")
    private String username;

    /**
     * SM2 加密后的密码密文
     */
    @Schema(description = "SM2 加密后的密码密文")
    private String password;

    /**
     * 邮箱（验证码登录）
     */
    @Schema(description = "邮箱（验证码登录）")
    private String email;

    /**
     * 邮箱验证码
     */
    @Schema(description = "邮箱验证码")
    private String otpCode;

    /**
     * 验证码通道（预留，当前仅 email）
     */
    @Schema(description = "验证码通道（预留，当前仅 email）")
    private String channel;

    /**
     * 图形验证码标识
     */
    @Schema(description = "图形验证码标识")
    private String captchaId;

    /**
     * 图形验证码答案
     */
    @Schema(description = "图形验证码答案")
    private String captchaCode;
}
