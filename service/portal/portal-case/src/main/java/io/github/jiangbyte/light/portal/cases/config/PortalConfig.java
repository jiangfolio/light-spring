package io.github.jiangbyte.light.portal.cases.config;

import io.github.jiangbyte.light.infrastructure.security.crypto.Sm2PasswordCipher;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * portal 应用基础 Bean。
 */
@Configuration
@EnableConfigurationProperties(PortalConfig.AppProperties.class)
public class PortalConfig {

    @Bean
    public Sm2PasswordCipher sm2PasswordCipher(
            @Value("${light.pwd.private-key}") String privateKeyHex) {
        return new Sm2PasswordCipher(privateKeyHex);
    }

    @Data
    @ConfigurationProperties(prefix = "light")
    public static class AppProperties {

        /**
         * 门户前端基址（拼接找回密码重置链接等）
         */
        private String frontendBaseUrl = "http://127.0.0.1:8082";
    }
}
