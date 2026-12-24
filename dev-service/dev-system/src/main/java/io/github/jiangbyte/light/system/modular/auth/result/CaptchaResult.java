package io.github.jiangbyte.light.system.modular.auth.result;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 图形验证码响应。
 */
@Data
@Schema(description = "图形验证码响应")
public class CaptchaResult {
    @Schema(description = "captchaId")
    private String captchaId;
    @Schema(description = "captchaImage")
    private String captchaImage;
}
