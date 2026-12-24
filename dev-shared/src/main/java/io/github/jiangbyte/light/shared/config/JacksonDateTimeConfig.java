package io.github.jiangbyte.light.shared.config;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ext.javatime.ser.LocalDateTimeSerializer;
import tools.jackson.databind.module.SimpleModule;

/**
 * HTTP JSON 中的 LocalDateTime 统一输出为 yyyy-MM-dd HH:mm:ss。
 */
@Configuration
public class JacksonDateTimeConfig {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Bean
    public JsonMapperBuilderCustomizer localDateTimeCustomizer() {
        return builder -> {
            SimpleModule module = new SimpleModule("light-java-time");
            module.addSerializer(
                    LocalDateTime.class, new LocalDateTimeSerializer(DATE_TIME_FORMATTER));
            builder.addModule(module);
        };
    }
}
