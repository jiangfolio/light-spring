package io.github.jiangbyte.light.system.modular.auth.result;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录响应。
 */
@Data
@Schema(description = "登录响应")
public class LoginResult {
    @Schema(description = "登录令牌")
    private String token;

    /**
     * 1 需强制改密，0 否
     */
    @Schema(description = "1 需强制改密，0 否；JSON 为数字字符串")
    private Integer mustChangePassword;

    @Schema(description = "user")
    private LoginUserResult user;
}
