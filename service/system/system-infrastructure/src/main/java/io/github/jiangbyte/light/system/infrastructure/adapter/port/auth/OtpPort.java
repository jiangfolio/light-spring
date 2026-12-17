package io.github.jiangbyte.light.system.infrastructure.adapter.port.auth;

import io.github.jiangbyte.light.system.domain.shared.adapter.port.IOtpPort;
import io.github.jiangbyte.light.system.infrastructure.support.OtpSupport;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 邮箱 OTP 端口实现。
 */
@Component
@RequiredArgsConstructor
public class OtpPort implements IOtpPort {

    private final OtpSupport support;

    @Override
    public void send(String scene, String email) {
        support.send(scene, email);
    }

    @Override
    public boolean verify(String scene, String email, String code) {
        return support.verify(scene, email, code);
    }

    @Override
    public boolean verifyCapped(String scene, String email, String code, int maxAttempts) {
        return support.verifyCapped(scene, email, code, maxAttempts);
    }

    @Override
    public String normalizeEmail(String raw) {
        return OtpSupport.normalizeEmail(raw);
    }

    @Override
    public boolean validEmail(String email) {
        return OtpSupport.validEmail(email);
    }
}
