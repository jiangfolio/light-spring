package io.github.jiangbyte.light.portal.modular.auth.result;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录响应。
 */
@Data
@Schema(description = "登录响应")
public class LoginResult {

    /**
     * 会话 token
     */
    @Schema(description = "会话 token")
    private String token;

    /**
     * 是否强制改密："1" 是 "0" 否
     */
    @Schema(description = "是否强制改密：'1' 是 '0' 否；JSON 为数字字符串")
    private Integer mustChangePassword;

    /**
     * 登录用户信息
     */
    @Schema(description = "登录用户信息")
    private LoginUserResult user;
}
