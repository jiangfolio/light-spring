package io.github.jiangbyte.light.system.modular.auth.result;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 图形验证码响应。
 */
@Data
public class CaptchaResult {
    private String captchaId;
    private String captchaImage;
}
