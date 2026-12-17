package io.github.jiangbyte.light.system.trigger.http.role;

import io.github.jiangbyte.light.types.auth.LoginTypes;
import io.github.jiangbyte.light.infrastructure.security.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.api.role.IRoleResourceApi;
import io.github.jiangbyte.light.system.api.role.param.RoleBindResourcesParam;
import io.github.jiangbyte.light.system.cases.role.service.IRoleResourceCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 角色资源绑定接口。
 */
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
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_BIND_RESOURCES, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "角色",
            name = "bind",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "角色：bind",
            failSummary = "角色：bind失败：#{#safeError}")
    @PostMapping("/bind")
    public ApiResponse<Void> bind(@RequestBody @Valid RoleBindResourcesParam req) {
        roleResourceCase.bind(req);
        return ApiResponse.ok();
    }

    /**
     * 角色-解绑资源。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_UNBIND_RESOURCES, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "角色",
            name = "unbind",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "角色：unbind",
            failSummary = "角色：unbind失败：#{#safeError}")
    @PostMapping("/unbind")
    public ApiResponse<Void> unbind(@RequestBody @Valid RoleBindResourcesParam req) {
        roleResourceCase.unbind(req);
        return ApiResponse.ok();
    }
}
