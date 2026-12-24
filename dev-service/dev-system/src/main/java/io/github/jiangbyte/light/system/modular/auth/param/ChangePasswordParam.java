package io.github.jiangbyte.light.system.modular.auth.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 修改密码入参。
 */
@Data
@Schema(description = "修改密码入参")
public class ChangePasswordParam {
    @NotBlank(message = "请输入当前密码")
    @Schema(description = "oldPassword")
    private String oldPassword;

    @NotBlank(message = "请输入新密码")
    @Schema(description = "newPassword")
    private String newPassword;
}
