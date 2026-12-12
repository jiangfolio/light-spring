package io.github.jiangbyte.light.system.domain.shared.adapter.port;

/**
 * 邮箱 OTP 端口。
 */
public interface IOtpPort {

    String SCENE_LOGIN = "login";
    String SCENE_BIND = "bind_email";
    int MAX_BIND_VERIFY_ATTEMPTS = 5;

    void send(String scene, String email);

    boolean verify(String scene, String email, String code);

    boolean verifyCapped(String scene, String email, String code, int maxAttempts);

    String normalizeEmail(String raw);

    boolean validEmail(String email);
}
