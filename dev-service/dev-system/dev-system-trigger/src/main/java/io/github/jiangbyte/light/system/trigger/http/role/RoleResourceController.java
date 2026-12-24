package io.github.jiangbyte.light.system.trigger.http.role;

import io.github.jiangbyte.light.shared.core.LoginTypes;
import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.system.api.role.IRoleResourceApi;
import io.github.jiangbyte.light.system.api.role.param.RoleBindResourcesParam;
import io.github.jiangbyte.light.system.cases.role.service.IRoleResourceCase;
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
 * 角色资源绑定接口。
 */
@Tag(name = "角色资源绑定接口")
@RestController
@RequestMapping("/api/v1/role/resource")
@RequiredArgsConstructor
@AuditLog(module = "角色")
public class RoleResourceController implements IRoleResourceApi {

    private final IRoleResourceCase roleResourceCase;

    /**
     * 角色-绑定资源（需二次确认）。
     */
    @Override
    @SaCheckPermission(value = "system:role:bind_resources", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "角色",
            name = "bind",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "角色：bind",
            failSummary = "角色：bind失败：#{#safeError}")
    @Operation(summary = "角色-绑定资源（需二次确认）")
    @NoRepeat
    @PostMapping("/bind")
    public Result<Void> bind(@RequestBody @Valid RoleBindResourcesParam req) {
        roleResourceCase.bind(req);
        return Result.success();
    }

    /**
     * 角色-解绑资源。
     */
    @Override
    @SaCheckPermission(value = "system:role:unbind_resources", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "角色",
            name = "unbind",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "角色：unbind",
            failSummary = "角色：unbind失败：#{#safeError}")
    @Operation(summary = "角色-解绑资源")
    @NoRepeat
    @PostMapping("/unbind")
    public Result<Void> unbind(@RequestBody @Valid RoleBindResourcesParam req) {
        roleResourceCase.unbind(req);
        return Result.success();
    }
}
