package io.github.jiangbyte.light.portal.modular.auth.param;

import lombok.Data;

/**
 * 忘记密码-重置入参（凭邮件链接中的一次性令牌）。
 */
@Data
public class ForgotResetParam {

    /**
     * 重置令牌（邮件链接携带，不携带邮箱）
     */
    private String token;

    /**
     * SM2 加密后的新密码密文
     */
    private String newPassword;
}
