package io.github.jiangbyte.light.system.api.user;

import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.api.user.param.UserBindRolesParam;

/**
 * 用户角色绑定 HTTP 契约。
 */
public interface IUserRoleApi {

    /**
     * 用户-绑定角色。
     */
    ApiResponse<Void> bind(UserBindRolesParam req);

    /**
     * 用户-解绑角色。
     */
    ApiResponse<Void> unbind(UserBindRolesParam req);
}
