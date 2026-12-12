package io.github.jiangbyte.light.system.config;

import io.github.jiangbyte.light.infrastructure.security.crypto.Sm2PasswordCipher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * system 服务基础 Bean：SM2 密码机（对象存储见 StorageConfig / StorageManager）。
 */
@Configuration
public class SystemBeanConfig {

    /**
     * SM2 传输密码解密器，私钥来自 light.pwd.private-key 配置。
     */
    @Bean
    public Sm2PasswordCipher sm2PasswordCipher(
            @Value("${light.pwd.private-key}") String privateKeyHex) {
        return new Sm2PasswordCipher(privateKeyHex);
    }
}
