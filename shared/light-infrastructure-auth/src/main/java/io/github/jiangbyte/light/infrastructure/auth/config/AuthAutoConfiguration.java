package io.github.jiangbyte.light.infrastructure.auth.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Auth 层自动装配：默认 Sa-Token 拦截（应用可提供 saTokenWebConfig 覆盖）。
 */
@Configuration
@Import(SaTokenConfig.class)
public class AuthAutoConfiguration {
}
