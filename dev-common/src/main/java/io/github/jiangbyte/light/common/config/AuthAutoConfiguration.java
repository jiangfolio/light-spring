package io.github.jiangbyte.light.common.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Auth 层自动装配：默认 Sa-Token 拦截（应用可提供 saTokenWebConfig 覆盖）。
 */
@Configuration
@EnableConfigurationProperties(AppSecurityProperties.class)
@Import({SaTokenConfig.class, OpenApiConfiguration.class})
public class AuthAutoConfiguration {
}
