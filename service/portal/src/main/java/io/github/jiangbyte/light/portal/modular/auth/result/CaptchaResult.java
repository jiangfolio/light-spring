package io.github.jiangbyte.light.portal.modular.auth.result;

import lombok.Data;

/**
 * 图形验证码响应。
 */
@Data
public class CaptchaResult {

    /**
     * 验证码标识（提交时原样携带）
     */
    private String captchaId;

    /**
     * 验证码图片（data URI 形态）
     */
    private String captchaImage;
}
