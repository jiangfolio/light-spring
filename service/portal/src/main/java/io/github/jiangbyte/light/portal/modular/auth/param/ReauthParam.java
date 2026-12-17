package io.github.jiangbyte.light.portal.modular.auth.param;

import lombok.Data;

/**
 * 二次确认入参。
 */
@Data
public class ReauthParam {

    /**
     * SM2 加密后的密码密文
     */
    private String password;
}
