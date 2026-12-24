package io.github.jiangbyte.light.common.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class JacksonDateTimeConfigTest {

    @Test
    void writesLocalDateTimeWithoutIsoSeparatorOrMilliseconds() {
        JsonMapper.Builder builder = JsonMapper.builder();
        new JacksonDateTimeConfig().localDateTimeCustomizer().customize(builder);
        JsonMapper mapper = builder.build();

        String json =
                mapper.writeValueAsString(
                        LocalDateTime.of(2026, 12, 24, 13, 41, 33, 842_000_000));

        assertThat(json).isEqualTo("\"2026-12-24 13:41:33\"");
    }
}
