package io.github.jiangbyte.light.system.cases.user.service;

import io.github.jiangbyte.light.system.api.user.param.UserResourcesParam;
import io.github.jiangbyte.light.system.api.user.result.UserResourcesResult;

/**
 * 用户资源树用例接口。
 */
public interface IUserResourceCase {

    /**
     * 查询用户资源树与权限码；user_id 缺省取当前登录人，且仅允许查询本人。
     */
    UserResourcesResult resources(UserResourcesParam query);
}
