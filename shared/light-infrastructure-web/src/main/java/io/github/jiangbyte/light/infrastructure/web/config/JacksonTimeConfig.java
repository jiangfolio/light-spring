package io.github.jiangbyte.light.infrastructure.web.config;

import io.github.jiangbyte.light.types.util.TimeUtil;

import java.time.LocalDateTime;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ext.javatime.deser.LocalDateTimeDeserializer;
import tools.jackson.databind.ext.javatime.ser.LocalDateTimeSerializer;
import tools.jackson.databind.module.SimpleModule;

/**
 * 出入站 LocalDateTime 统一 yyyy-MM-dd HH:mm:ss（全局 Jackson，替代手写 format）。
 */
@Configuration
public class JacksonTimeConfig {

    @Bean
    public JsonMapperBuilderCustomizer localDateTimeFormatCustomizer() {
        return builder -> {
            SimpleModule module = new SimpleModule("light-local-date-time");
            module.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(TimeUtil.STD));
            module.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(TimeUtil.STD));
            builder.addModule(module);
        };
    }
}
