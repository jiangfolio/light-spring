package io.github.jiangbyte.light.system.infrastructure.adapter.port.auth;

import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICaptchaPort;
import io.github.jiangbyte.light.system.infrastructure.support.CaptchaSupport;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 图形验证码端口实现。
 */
@Component
@RequiredArgsConstructor
public class CaptchaPort implements ICaptchaPort {

    private final CaptchaSupport support;

    @Override
    public IssuedCaptcha issue() {
        CaptchaSupport.IssuedCaptcha issued = support.issue();
        return new IssuedCaptcha(issued.captchaId(), issued.captchaImage());
    }

    @Override
    public boolean verify(String captchaId, String code) {
        return support.verify(captchaId, code);
    }
}
