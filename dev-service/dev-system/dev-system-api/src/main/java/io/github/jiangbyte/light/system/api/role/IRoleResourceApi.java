package io.github.jiangbyte.light.system.api.role;

import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.system.api.role.param.RoleBindResourcesParam;

/**
 * 角色资源绑定 HTTP 契约。
 */
public interface IRoleResourceApi {

    /**
     * 角色-绑定资源（需二次确认）。
     */
    Result<Void> bind(RoleBindResourcesParam req);

    /**
     * 角色-解绑资源。
     */
    Result<Void> unbind(RoleBindResourcesParam req);
}
