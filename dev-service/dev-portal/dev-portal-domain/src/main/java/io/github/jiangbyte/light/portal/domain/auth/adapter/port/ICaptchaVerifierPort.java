package io.github.jiangbyte.light.portal.domain.auth.adapter.port;

import io.github.jiangbyte.light.shared.core.LoginTypes;

/**
 * 门户图形验证码校验端口。
 */
public interface ICaptchaVerifierPort {

    String CAPTCHA_KEY_PREFIX = "app:portal:captcha:";

    void require(String captchaId, String captchaCode);

    void checkIfPresent(String captchaId, String captchaCode);
}
