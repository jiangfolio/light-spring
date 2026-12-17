package io.github.jiangbyte.light.portal.modular.auth.param;

import lombok.Data;

/**
 * 修改密码入参。
 */
@Data
public class ChangePasswordParam {

    /**
     * SM2 加密后的原密码密文
     */
    private String oldPassword;

    /**
     * SM2 加密后的新密码密文
     */
    private String newPassword;
}
