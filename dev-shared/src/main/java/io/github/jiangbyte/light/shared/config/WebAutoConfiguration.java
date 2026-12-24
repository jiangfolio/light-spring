package io.github.jiangbyte.light.shared.config;

import io.github.jiangbyte.light.shared.web.GlobalExceptionHandler;
import io.github.jiangbyte.light.shared.web.CsvExporter;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Web 层自动装配：全局异常、CSV、Jackson 时间与数字字符串。
 */
@Configuration
@Import({
    GlobalExceptionHandler.class,
    CsvExporter.class,
    JacksonDateTimeConfig.class,
    JacksonQueryBindingConfig.class,
    JacksonNumberConfig.class
})
public class WebAutoConfiguration {
}
