package io.github.jiangbyte.light.portal.modular.auth.result;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录用户信息。
 */
@Data
@Schema(description = "登录用户信息")
public class LoginUserResult {

    /**
     * 用户 ID（数字字符串）
     */
    @Schema(description = "用户 ID（数字字符串）")
    private Long id;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String username;

    /**
     * 昵称
     */
    @Schema(description = "昵称")
    private String nickname;

    /**
     * 头像 object_key
     */
    @Schema(description = "头像 object_key")
    private String avatar;

    /**
     * 绑定邮箱（未绑定为空串）
     */
    @Schema(description = "绑定邮箱（未绑定为空串）")
    private String email;
}
