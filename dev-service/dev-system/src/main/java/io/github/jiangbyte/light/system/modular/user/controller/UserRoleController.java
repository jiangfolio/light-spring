package io.github.jiangbyte.light.system.modular.user.controller;

import io.github.jiangbyte.light.common.core.LoginTypes;
import io.github.jiangbyte.light.common.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.core.response.Result;
import io.github.jiangbyte.light.system.modular.user.param.UserBindRolesParam;
import io.github.jiangbyte.light.system.modular.user.service.UserRoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.github.jiangbyte.light.common.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 用户角色绑定接口。
 */
@Tag(name = "用户角色绑定接口")
@RestController
@RequestMapping("/api/v1/user/role")
@RequiredArgsConstructor
@AuditLog(module = "用户")
public class UserRoleController {

    private final UserRoleService userRoleService;

    /**
     * 用户-绑定角色。
     */
    @SaCheckPermission(value = "system:user:bind_roles", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "用户",
            name = "bind",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "用户：bind",
            failSummary = "用户：bind失败：#{#safeError}")
    @Operation(summary = "用户-绑定角色")
    @NoRepeat
    @PostMapping("/bind")
    public Result<Void> bind(@RequestBody @Valid UserBindRolesParam req) {
        userRoleService.bind(req);
        return Result.success();
    }

    /**
     * 用户-解绑角色。
     */
    @SaCheckPermission(value = "system:user:unbind_roles", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "用户",
            name = "unbind",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "用户：unbind",
            failSummary = "用户：unbind失败：#{#safeError}")
    @Operation(summary = "用户-解绑角色")
    @NoRepeat
    @PostMapping("/unbind")
    public Result<Void> unbind(@RequestBody @Valid UserBindRolesParam req) {
        userRoleService.unbind(req);
        return Result.success();
    }
}
