package io.github.jiangbyte.light.shared.config;

import io.github.jiangbyte.light.shared.cache.appcfg.AppConfigService;
import io.github.jiangbyte.light.shared.core.norepeat.NoRepeatAspect;
import io.github.jiangbyte.light.shared.mail.MailSender;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 运营能力装配：邮件投递与防重复提交切面。
 */
@AutoConfiguration
public class OpsAutoConfiguration {

    /**
     * 邮件发送器：依赖各应用装配的 AppConfigService。
     */
    @Bean
    @ConditionalOnBean(AppConfigService.class)
    public MailSender mailSender(AppConfigService appConfigService) {
        return new MailSender(appConfigService);
    }

    /**
     * 防重复提交切面。
     */
    @Bean
    @ConditionalOnBean(StringRedisTemplate.class)
    public NoRepeatAspect noRepeatAspect(StringRedisTemplate redis) {
        return new NoRepeatAspect(redis);
    }
}
