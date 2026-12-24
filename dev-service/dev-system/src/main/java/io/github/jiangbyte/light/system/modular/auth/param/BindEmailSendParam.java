package io.github.jiangbyte.light.system.modular.auth.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 绑定邮箱-发送验证码入参。
 */
@Data
@Schema(description = "绑定邮箱-发送验证码入参")
public class BindEmailSendParam {
    @NotBlank(message = "邮箱不能为空")
    @Schema(description = "邮箱")
    private String email;

    @NotBlank(message = "验证码不能为空")
    @Schema(description = "captchaId")
    private String captchaId;

    @NotBlank(message = "验证码不能为空")
    @Schema(description = "captchaCode")
    private String captchaCode;

    @Schema(description = "channel")
    private String channel;
}
