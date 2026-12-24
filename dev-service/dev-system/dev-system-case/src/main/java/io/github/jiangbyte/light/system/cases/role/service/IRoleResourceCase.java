package io.github.jiangbyte.light.system.cases.role.service;

import io.github.jiangbyte.light.system.api.role.param.RoleBindResourcesParam;

/**
 * 角色资源绑定用例接口。
 */
public interface IRoleResourceCase {

    /**
     * 绑定资源：需二次确认票据；已绑定的跳过。
     */
    void bind(RoleBindResourcesParam req);

    /**
     * 解绑资源：需二次确认；按角色与资源集合删除（SafeIn 分批）。
     */
    void unbind(RoleBindResourcesParam req);
}
