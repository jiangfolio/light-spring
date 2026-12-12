package io.github.jiangbyte.light.system.modular.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录响应。
 */
@Data
public class LoginResp {
    private String token;

    /**
     * 1 需强制改密，0 否
     */
    private String mustChangePassword;

    private LoginUser user;
}
