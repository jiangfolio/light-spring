package io.github.jiangbyte.light.portal.modular.auth.param;

import lombok.Data;

/**
 * 自助注册入参。
 */
@Data
public class RegisterParam {

    /**
     * 用户名（3~32 位字母数字下划线）
     */
    private String username;

    /**
     * SM2 加密后的密码密文
     */
    private String password;

    /**
     * 昵称（可选，缺省回落用户名）
     */
    private String nickname;

    /**
     * 邮箱（可选）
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
}
