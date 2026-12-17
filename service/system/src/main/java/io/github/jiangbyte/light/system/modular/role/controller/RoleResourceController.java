package io.github.jiangbyte.light.system.modular.role.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.role.param.RoleBindResourcesParam;
import io.github.jiangbyte.light.system.modular.role.service.RoleResourceService;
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
public class RoleResourceController {

    private final RoleResourceService roleResourceService;

    /**
     * 角色-绑定资源（需二次确认）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_BIND_RESOURCES, type = "system")
    @PostMapping("/bind")
    public ApiResponse<Void> bind(@RequestBody @Valid RoleBindResourcesParam req) {
        roleResourceService.bind(req);
        return ApiResponse.ok();
    }

    /**
     * 角色-解绑资源。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ROLE_UNBIND_RESOURCES, type = "system")
    @PostMapping("/unbind")
    public ApiResponse<Void> unbind(@RequestBody @Valid RoleBindResourcesParam req) {
        roleResourceService.unbind(req);
        return ApiResponse.ok();
    }
}
