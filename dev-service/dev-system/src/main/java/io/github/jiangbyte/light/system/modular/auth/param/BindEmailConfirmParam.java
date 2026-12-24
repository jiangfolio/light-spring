package io.github.jiangbyte.light.system.modular.auth.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 绑定邮箱-确认入参。
 */
@Data
@Schema(description = "绑定邮箱-确认入参")
public class BindEmailConfirmParam {
    @NotBlank(message = "邮箱不能为空")
    @Schema(description = "邮箱")
    private String email;

    @NotBlank(message = "请输入验证码")
    @Schema(description = "otpCode")
    private String otpCode;

    @Schema(description = "channel")
    private String channel;
}
