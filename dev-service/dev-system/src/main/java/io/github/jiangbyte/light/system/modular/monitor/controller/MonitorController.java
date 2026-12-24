package io.github.jiangbyte.light.system.modular.monitor.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.core.LoginTypes;
import io.github.jiangbyte.light.common.core.audit.AuditLog;
import io.github.jiangbyte.light.common.core.response.Result;
import io.github.jiangbyte.light.system.modular.monitor.result.MonitorNetworkResult;
import io.github.jiangbyte.light.system.modular.monitor.result.MonitorServerResult;
import io.github.jiangbyte.light.system.modular.monitor.service.MonitorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 服务监控接口：需登录与权限，不公开。
 */
@Tag(name = "服务监控")
@RestController
@RequestMapping("/api/v1/monitor")
@RequiredArgsConstructor
@AuditLog(module = "服务监控")
public class MonitorController {

    private final MonitorService monitorService;

    @Operation(summary = "服务器监控")
    @SaCheckPermission(value = "system:monitor:server", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "服务监控",
            name = "服务器",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "服务监控：服务器",
            failSummary = "服务监控：服务器失败：#{#safeError}")
    @GetMapping("/server")
    public Result<MonitorServerResult> server() {
        return Result.success(monitorService.server());
    }

    @Operation(summary = "网络监控")
    @SaCheckPermission(value = "system:monitor:network", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "服务监控",
            name = "网络",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "服务监控：网络",
            failSummary = "服务监控：网络失败：#{#safeError}")
    @GetMapping("/network")
    public Result<MonitorNetworkResult> network() {
        return Result.success(monitorService.network());
    }
}
