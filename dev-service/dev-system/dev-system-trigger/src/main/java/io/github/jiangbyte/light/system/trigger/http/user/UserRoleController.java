package io.github.jiangbyte.light.system.trigger.http.user;

import io.github.jiangbyte.light.shared.core.LoginTypes;
import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.system.api.user.IUserRoleApi;
import io.github.jiangbyte.light.system.api.user.param.UserBindRolesParam;
import io.github.jiangbyte.light.system.cases.user.service.IUserRoleCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.github.jiangbyte.light.shared.core.norepeat.NoRepeat;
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
public class UserRoleController implements IUserRoleApi {

    private final IUserRoleCase userRoleCase;

    /**
     * 用户-绑定角色。
     */
    @Override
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
        userRoleCase.bind(req);
        return Result.success();
    }

    /**
     * 用户-解绑角色。
     */
    @Override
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
        userRoleCase.unbind(req);
        return Result.success();
    }
}
