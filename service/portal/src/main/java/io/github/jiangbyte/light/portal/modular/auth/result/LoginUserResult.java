package io.github.jiangbyte.light.portal.modular.auth.result;

import lombok.Data;

/**
 * 登录用户信息。
 */
@Data
public class LoginUserResult {

    /**
     * 用户 ID（数字字符串）
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像 object_key
     */
    private String avatar;

    /**
     * 绑定邮箱（未绑定为空串）
     */
    private String email;
}
