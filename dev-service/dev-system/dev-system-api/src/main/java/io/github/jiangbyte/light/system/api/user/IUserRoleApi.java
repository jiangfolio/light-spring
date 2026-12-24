package io.github.jiangbyte.light.system.api.user;

import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.system.api.user.param.UserBindRolesParam;

/**
 * 用户角色绑定 HTTP 契约。
 */
public interface IUserRoleApi {

    /**
     * 用户-绑定角色。
     */
    Result<Void> bind(UserBindRolesParam req);

    /**
     * 用户-解绑角色。
     */
    Result<Void> unbind(UserBindRolesParam req);
}
