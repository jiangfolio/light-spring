package io.github.jiangbyte.light.system.domain.shared.adapter.port;

/**
 * 图形验证码端口。
 */
public interface ICaptchaPort {

    IssuedCaptcha issue();

    boolean verify(String captchaId, String code);

    record IssuedCaptcha(String captchaId, String captchaImage) {}
}
