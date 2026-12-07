package io.github.jiangbyte.light.system.modular.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** 认证域契约：验证码、登录、公钥、二次确认、邮箱与密码。 说明：请求体字段为驼峰，经 Jackson SNAKE_CASE 策略映射为下划线出入参。 */
public final class AuthDtos {

  private AuthDtos() {}

  /** 图形验证码响应。 */
  @Data
  public static class CaptchaResp {
    private String captchaId;
    private String captchaImage;
  }

  /** 登录入参（账密或邮箱验证码二选一）。 */
  @Data
  public static class LoginReq {
    /** password | email_otp，默认 password */
    private String loginType;

    private String username;
    private String password;
    private String email;
    private String otpCode;

    /** email | sms，默认 email */
    private String channel;

    private String captchaId;
    private String captchaCode;
  }

  /** 登录用户快照。 */
  @Data
  public static class LoginUser {
    private String id;
    private String username;
    private String nickname;
    private String avatar;
    private String orgId;
    private String email;
  }

  /** 登录响应。 */
  @Data
  public static class LoginResp {
    private String token;

    /** 1 需强制改密，0 否 */
    private String mustChangePassword;

    private LoginUser user;
  }

  /** 国密公钥响应。 */
  @Data
  public static class PublicKeyResp {
    private String publicKey;
  }

  /** 二次确认入参。 */
  @Data
  public static class ReauthReq {
    @NotBlank(message = "请输入当前密码")
    private String password;
  }

  /** 二次确认响应。 */
  @Data
  public static class ReauthResp {
    private String reauthTicket;
  }

  /** 绑定邮箱-发送验证码入参。 */
  @Data
  public static class BindEmailSendReq {
    @NotBlank(message = "邮箱不能为空")
    private String email;

    @NotBlank(message = "验证码不能为空")
    private String captchaId;

    @NotBlank(message = "验证码不能为空")
    private String captchaCode;

    private String channel;
  }

  /** 绑定邮箱-确认入参。 */
  @Data
  public static class BindEmailConfirmReq {
    @NotBlank(message = "邮箱不能为空")
    private String email;

    @NotBlank(message = "请输入验证码")
    private String otpCode;

    private String channel;
  }

  /** 发送邮箱登录验证码入参。 */
  @Data
  public static class SendEmailCodeReq {
    @NotBlank(message = "邮箱不能为空")
    private String email;

    @NotBlank(message = "验证码不能为空")
    private String captchaId;

    @NotBlank(message = "验证码不能为空")
    private String captchaCode;

    private String channel;
  }

  /** 修改密码入参。 */
  @Data
  public static class ChangePasswordReq {
    @NotBlank(message = "请输入当前密码")
    private String oldPassword;

    @NotBlank(message = "请输入新密码")
    private String newPassword;
  }

  /** 忘记密码-发送验证码入参。 */
  @Data
  public static class ForgotSendCodeReq {
    @NotBlank(message = "邮箱不能为空")
    private String email;

    @NotBlank(message = "验证码不能为空")
    private String captchaId;

    @NotBlank(message = "验证码不能为空")
    private String captchaCode;

    private String channel;
  }

  /** 忘记密码-重置入参。 */
  @Data
  public static class ForgotResetReq {
    @NotBlank(message = "重置令牌不能为空")
    private String token;

    @NotBlank(message = "请输入新密码")
    private String newPassword;
  }
}
