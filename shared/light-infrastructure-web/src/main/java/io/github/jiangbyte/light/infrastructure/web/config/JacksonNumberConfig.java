package io.github.jiangbyte.light.infrastructure.web.config;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.core.json.JsonWriteFeature;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.cfg.CoercionAction;
import tools.jackson.databind.cfg.CoercionInputShape;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.type.LogicalType;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.module.SimpleModule;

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
            SimpleModule pageModule = new SimpleModule("light-mybatis-plus-page");
            pageModule.addSerializer(Page.class, new PageJsonSerializer());
            builder.addModule(pageModule);
            // 2. 入站：允许 "123" 形式的字符串强制转为整型/长整型
            builder.withCoercionConfig(
                    LogicalType.Integer,
                    cfg -> cfg.setCoercion(CoercionInputShape.String, CoercionAction.TryConvert));
        };
    }

    /**
     * Page 的公开元数据固定为数值；records 内的业务字段继续遵循上面的全局规则。
     */
    static final class PageJsonSerializer extends ValueSerializer<Page> {

        @Override
        public void serialize(Page page, JsonGenerator generator, SerializationContext context) {
            generator.writeStartObject();
            generator.writeName("records");
            generator.writeStartArray();
            for (Object record : page.getRecords()) {
                if (record == null) {
                    generator.writeNull();
                } else {
                    serializeRecord(record, generator, context);
                }
            }
            generator.writeEndArray();
            writeNumberProperty(generator, "total", page.getTotal());
            writeNumberProperty(generator, "size", page.getSize());
            writeNumberProperty(generator, "current", page.getCurrent());
            writeNumberProperty(generator, "pages", page.getPages());
            generator.writeEndObject();
        }

        private static void writeNumberProperty(
                JsonGenerator generator, String name, long value) {
            generator.writeName(name);
            generator.writeRawValue(Long.toString(value));
        }

        @SuppressWarnings({"rawtypes", "unchecked"})
        private static void serializeRecord(
                Object record, JsonGenerator generator, SerializationContext context) {
            ValueSerializer serializer = context.findRootValueSerializer(record.getClass());
            serializer.serialize(record, generator, context);
        }
    }
}
