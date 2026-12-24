package io.github.jiangbyte.light.portal.infrastructure.adapter.port.auth;

import io.github.jiangbyte.light.portal.domain.auth.adapter.port.ICaptchaVerifierPort;
import io.github.jiangbyte.light.portal.infrastructure.support.CaptchaVerifier;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 门户图形验证码校验端口实现。
 */
@Component
@RequiredArgsConstructor
public class CaptchaVerifierPort implements ICaptchaVerifierPort {

    private final CaptchaVerifier verifier;

    @Override
    public void require(String captchaId, String captchaCode) {
        verifier.require(captchaId, captchaCode);
    }

    @Override
    public void checkIfPresent(String captchaId, String captchaCode) {
        verifier.checkIfPresent(captchaId, captchaCode);
    }
}
