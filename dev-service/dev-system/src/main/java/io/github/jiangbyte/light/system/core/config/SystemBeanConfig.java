package io.github.jiangbyte.light.system.core.config;

import io.github.jiangbyte.light.common.core.crypto.Sm2PasswordCipher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * system 服务基础 Bean：SM2 密码机（对象存储见 StorageConfig / StorageManager）。
 */
@Configuration
public class SystemBeanConfig {

    /**
     * SM2 传输密码解密器，私钥来自 app.pwd.private-key 配置。
     */
    @Bean
    public Sm2PasswordCipher sm2PasswordCipher(
            @Value("${app.pwd.private-key}") String privateKeyHex) {
        return new Sm2PasswordCipher(privateKeyHex);
    }
}
