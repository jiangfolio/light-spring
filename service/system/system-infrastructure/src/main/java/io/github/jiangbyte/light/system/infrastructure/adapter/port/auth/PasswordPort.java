package io.github.jiangbyte.light.system.infrastructure.adapter.port.auth;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import io.github.jiangbyte.light.infrastructure.security.crypto.Sm2PasswordCipher;
import io.github.jiangbyte.light.infrastructure.security.password.PasswordPolicy;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAppConfigPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IPasswordPort;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 密码能力端口实现：SM2 传输解密 + BCrypt 哈希 + 复杂度策略（复用共享安全算法）。
 */
@Component
@RequiredArgsConstructor
public class PasswordPort implements IPasswordPort {

    private final Sm2PasswordCipher pwdCipher;
    private final IAppConfigPort appConfig;

    @Override
    public String decrypt(String cipherOrPlain) {
        return pwdCipher.decryptPassword(cipherOrPlain);
    }

    @Override
    public String hash(String plain) {
        return BCrypt.hashpw(plain, BCrypt.gensalt());
    }

    @Override
    public boolean matches(String passwordHash, String plain) {
        return StrUtil.isNotBlank(passwordHash) && BCrypt.checkpw(plain, passwordHash);
    }

    @Override
    public void validatePolicy(String plain) {
        int minLen = appConfig.getInt("auth.password_min_len", 8);
        boolean complexityEnabled = appConfig.getBool("auth.password_complexity_enabled", true);
        PasswordPolicy.validate(plain, minLen, complexityEnabled);
    }
}
