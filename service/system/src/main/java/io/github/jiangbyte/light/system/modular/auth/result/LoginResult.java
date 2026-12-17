package io.github.jiangbyte.light.system.modular.auth.result;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录响应。
 */
@Data
public class LoginResult {
    private String token;

    /**
     * 1 需强制改密，0 否
     */
    private Integer mustChangePassword;

    private LoginUserResult user;
}
