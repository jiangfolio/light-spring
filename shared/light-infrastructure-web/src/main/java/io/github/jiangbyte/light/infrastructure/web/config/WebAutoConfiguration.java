package io.github.jiangbyte.light.infrastructure.web.config;

import io.github.jiangbyte.light.infrastructure.web.exception.GlobalExceptionHandler;
import io.github.jiangbyte.light.infrastructure.web.csv.CsvExporter;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Web 层自动装配：全局异常、CSV、Jackson 时间与数字字符串。
 */
@Configuration
@Import({
    GlobalExceptionHandler.class,
    CsvExporter.class,
    JacksonTimeConfig.class,
    JacksonNumberConfig.class
})
public class WebAutoConfiguration {
}
