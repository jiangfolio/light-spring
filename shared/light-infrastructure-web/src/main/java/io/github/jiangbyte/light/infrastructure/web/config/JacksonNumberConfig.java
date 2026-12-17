package io.github.jiangbyte.light.infrastructure.web.config;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.core.json.JsonWriteFeature;
import tools.jackson.databind.cfg.CoercionAction;
import tools.jackson.databind.cfg.CoercionInputShape;
import tools.jackson.databind.type.LogicalType;

/**
 * 出入站数字统一为 JSON 数字字符串（与 API 契约一致），站内仍用 Long/Integer。
 */
@Configuration
public class JacksonNumberConfig {

    /**
     * 写出数字为字符串；读入时允许数字字符串落到 Integer/Long。
     */
    @Bean
    public JsonMapperBuilderCustomizer numberAsStringCustomizer() {
        return builder -> {
            // 1. 出站：数值类型序列化为 JSON 字符串，避免前端精度丢失
            builder.enable(JsonWriteFeature.WRITE_NUMBERS_AS_STRINGS);
            // 2. 入站：允许 "123" 形式的字符串强制转为整型/长整型
            builder.withCoercionConfig(
                    LogicalType.Integer,
                    cfg -> cfg.setCoercion(CoercionInputShape.String, CoercionAction.TryConvert));
        };
    }
}
