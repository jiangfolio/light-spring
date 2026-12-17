package io.github.jiangbyte.light.system.modular.user.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.user.param.UserBindRolesParam;
import io.github.jiangbyte.light.system.modular.user.service.UserRoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户角色绑定接口。
 */
@RestController
@RequestMapping("/api/v1/user/role")
@RequiredArgsConstructor
public class UserRoleController {

    private final UserRoleService userRoleService;

    /**
     * 用户-绑定角色。
     */
    @SaCheckPermission(value = Perm.SYSTEM_USER_BIND_ROLES, type = "system")
    @PostMapping("/bind")
    public ApiResponse<Void> bind(@RequestBody @Valid UserBindRolesParam req) {
        userRoleService.bind(req);
        return ApiResponse.ok();
    }

    /**
     * 用户-解绑角色。
     */
    @SaCheckPermission(value = Perm.SYSTEM_USER_UNBIND_ROLES, type = "system")
    @PostMapping("/unbind")
    public ApiResponse<Void> unbind(@RequestBody @Valid UserBindRolesParam req) {
        userRoleService.unbind(req);
        return ApiResponse.ok();
    }
}
