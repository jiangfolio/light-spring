package io.github.jiangbyte.light.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * MyBatis-Plus 自动装配。
 */
@Configuration
@Import(MybatisPlusConfig.class)
public class MybatisPlusAutoConfiguration {
}
