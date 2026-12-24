package io.github.jiangbyte.light.system.modular.auth.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 忘记密码-重置入参。
 */
@Data
@Schema(description = "忘记密码-重置入参")
public class ForgotResetParam {
    @NotBlank(message = "重置令牌不能为空")
    @Schema(description = "登录令牌")
    private String token;

    @NotBlank(message = "请输入新密码")
    @Schema(description = "newPassword")
    private String newPassword;
}
