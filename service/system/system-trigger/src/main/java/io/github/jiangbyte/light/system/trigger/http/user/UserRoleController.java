package io.github.jiangbyte.light.system.trigger.http.user;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.api.user.IUserRoleApi;
import io.github.jiangbyte.light.system.api.user.param.UserBindRolesParam;
import io.github.jiangbyte.light.system.cases.user.service.IUserRoleCase;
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
public class UserRoleController implements IUserRoleApi {

    private final IUserRoleCase userRoleCase;

    /**
     * 用户-绑定角色。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_USER_BIND_ROLES, type = "system")
    @PostMapping("/bind")
    public ApiResponse<Void> bind(@RequestBody @Valid UserBindRolesParam req) {
        userRoleCase.bind(req);
        return ApiResponse.ok();
    }

    /**
     * 用户-解绑角色。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_USER_UNBIND_ROLES, type = "system")
    @PostMapping("/unbind")
    public ApiResponse<Void> unbind(@RequestBody @Valid UserBindRolesParam req) {
        userRoleCase.unbind(req);
        return ApiResponse.ok();
    }
}
