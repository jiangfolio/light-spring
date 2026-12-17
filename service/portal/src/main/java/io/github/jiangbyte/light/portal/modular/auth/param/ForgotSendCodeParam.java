package io.github.jiangbyte.light.portal.modular.auth.param;

import lombok.Data;

/**
 * 忘记密码-发送验证码入参（公开接口）。
 */
@Data
public class ForgotSendCodeParam {

    /**
     * 已绑定邮箱
     */
    private String email;

    /**
     * 图形验证码标识（必填）
     */
    private String captchaId;

    /**
     * 图形验证码答案（必填）
     */
    private String captchaCode;

    /**
     * 验证码通道（预留，当前仅 email）
     */
    private String channel;
}
