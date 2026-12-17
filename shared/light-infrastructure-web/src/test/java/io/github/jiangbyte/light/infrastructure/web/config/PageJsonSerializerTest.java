package io.github.jiangbyte.light.infrastructure.web.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import tools.jackson.core.json.JsonWriteFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

class PageJsonSerializerTest {

    @Test
    void writesOnlyPublicPageFieldsWithNumericMetadata() {
        SimpleModule module = new SimpleModule("page-contract-test");
        module.addSerializer(Page.class, new JacksonNumberConfig.PageJsonSerializer());
        JsonMapper mapper =
                JsonMapper.builder()
                        .addModule(module)
                        .enable(JsonWriteFeature.WRITE_NUMBERS_AS_STRINGS)
                        .build();
        Page<Map<String, String>> page = new Page<>(2, 20, 45);
        page.setRecords(List.of(Map.of("id", "1")));

        String json = mapper.writeValueAsString(page);

        assertThat(json)
                .contains(
                        "\"records\":[{\"id\":\"1\"}]",
                        "\"total\":45",
                        "\"size\":20",
                        "\"current\":2",
                        "\"pages\":3")
                .doesNotContain("searchCount", "optimizeCountSql", "orders", "maxLimit");
    }
}
