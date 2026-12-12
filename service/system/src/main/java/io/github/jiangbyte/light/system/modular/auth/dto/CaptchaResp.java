package io.github.jiangbyte.light.system.modular.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 图形验证码响应。
 */
@Data
public class CaptchaResp {
    private String captchaId;
    private String captchaImage;
}
