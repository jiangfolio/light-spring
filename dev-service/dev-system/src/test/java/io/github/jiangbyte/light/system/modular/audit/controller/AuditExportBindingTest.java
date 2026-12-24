package io.github.jiangbyte.light.system.modular.audit.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.jiangbyte.light.common.web.CsvExporter;
import io.github.jiangbyte.light.system.core.support.ReauthSupport;
import io.github.jiangbyte.light.system.modular.audit.param.AuditLoginExportParam;
import io.github.jiangbyte.light.system.modular.audit.param.AuditOperExportParam;
import io.github.jiangbyte.light.system.modular.audit.service.AuditExportHandler;
import io.github.jiangbyte.light.system.modular.audit.service.AuditLoginService;
import io.github.jiangbyte.light.system.modular.audit.service.AuditOperService;

import jakarta.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class AuditExportBindingTest {

    @Mock
    private AuditOperService auditOperService;
    @Mock
    private AuditLoginService auditLoginService;
    @Mock
    private CsvExporter csvExporter;
    @Mock
    private ReauthSupport reauthSupport;
    @Mock
    private AuditExportHandler auditExportHandler;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        AuditOperController operController =
                new AuditOperController(
                        auditOperService, csvExporter, reauthSupport, auditExportHandler);
        AuditLoginController loginController =
                new AuditLoginController(
                        auditLoginService, csvExporter, reauthSupport, auditExportHandler);
        mockMvc =
                MockMvcBuilders.standaloneSetup(operController, loginController).build();
    }

    @Test
    void bindsSnakeCaseOperExportParameters() throws Exception {
        mockMvc.perform(
                        get("/api/v1/audit/oper/export")
                                .param("username", "superadmin")
                                .param("module", "审计")
                                .param("result", "success")
                                .param("created_from", "2026-12-17 00:00:00")
                                .param("created_to", "2026-12-24 23:59:59"))
                .andExpect(status().isOk());

        ArgumentCaptor<AuditOperExportParam> captor =
                ArgumentCaptor.forClass(AuditOperExportParam.class);
        verify(auditExportHandler).oper(captor.capture(), any(HttpServletResponse.class));
        assertThat(captor.getValue())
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
    }

    @Test
    void bindsSnakeCaseLoginExportParameters() throws Exception {
        mockMvc.perform(
                        get("/api/v1/audit/login/export")
                                .param("username", "superadmin")
                                .param("result", "success")
                                .param("created_from", "2026-12-17 00:00:00")
                                .param("created_to", "2026-12-24 23:59:59"))
                .andExpect(status().isOk());

        ArgumentCaptor<AuditLoginExportParam> captor =
                ArgumentCaptor.forClass(AuditLoginExportParam.class);
        verify(auditExportHandler).login(captor.capture(), any(HttpServletResponse.class));
        assertThat(captor.getValue())
                .extracting(
                        AuditLoginExportParam::getUsername,
                        AuditLoginExportParam::getResult,
                        AuditLoginExportParam::getCreatedFrom,
                        AuditLoginExportParam::getCreatedTo)
                .containsExactly(
                        "superadmin",
                        "success",
                        "2026-12-17 00:00:00",
                        "2026-12-24 23:59:59");
    }
}
