package io.github.jiangbyte.light.common.config;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.jiangbyte.light.system.modular.audit.param.AuditLoginExportParam;
import io.github.jiangbyte.light.system.modular.audit.param.AuditOperExportParam;
import lombok.Data;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class JacksonQueryBindingTest {

    @Test
    void bindsSnakeCaseAuditExportParametersToMutableQueryObjects() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addParameter("username", "superadmin");
        request.addParameter("module", "审计");
        request.addParameter("result", "success");
        request.addParameter("created_from", "2026-12-17 00:00:00");
        request.addParameter("created_to", "2026-12-24 23:59:59");

        AuditOperExportParam oper = new AuditOperExportParam();
        bind(oper, request);
        assertThat(oper)
                .extracting(
                        AuditOperExportParam::getUsername,
                        AuditOperExportParam::getModule,
                        AuditOperExportParam::getResult,
                        AuditOperExportParam::getCreatedFrom,
                        AuditOperExportParam::getCreatedTo)
                .containsExactly(
                        "superadmin",
                        "审计",
                        "success",
                        "2026-12-17 00:00:00",
                        "2026-12-24 23:59:59");

        AuditLoginExportParam login = new AuditLoginExportParam();
        bind(login, request);
        assertThat(login.getCreatedFrom()).isEqualTo("2026-12-17 00:00:00");
        assertThat(login.getCreatedTo()).isEqualTo("2026-12-24 23:59:59");
    }

    @Test
    void bindsNestedSnakeCasePropertiesGenerically() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addParameter("filter.original_name", "report.pdf");
        request.addParameter("filter.object_key", "sys/2026/report.pdf");
        NestedQuery query = new NestedQuery();

        bind(query, request);

        assertThat(query.getFilter().getOriginalName()).isEqualTo("report.pdf");
        assertThat(query.getFilter().getObjectKey()).isEqualTo("sys/2026/report.pdf");
    }

    private static void bind(Object target, MockHttpServletRequest request) {
        new JacksonQueryBindingConfig.JacksonNamingServletRequestDataBinder(
                        target,
                        "query",
                        new JacksonQueryBindingConfig.PropertyNames("SNAKE_CASE"))
                .bind(request);
    }

    @Data
    static class NestedQuery {
        private Filter filter;
    }

    @Data
    static class Filter {
        private String originalName;
        private String objectKey;
    }
}
