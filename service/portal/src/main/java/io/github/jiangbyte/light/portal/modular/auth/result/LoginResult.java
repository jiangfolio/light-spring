package io.github.jiangbyte.light.portal.modular.auth.result;

import lombok.Data;

/**
 * 登录响应。
 */
@Data
public class LoginResult {

    /**
     * 会话 token
     */
    private String token;

    /**
     * 是否强制改密："1" 是 "0" 否
     */
    private Integer mustChangePassword;

    /**
     * 登录用户信息
     */
    private LoginUserResult user;
}
