package io.github.jiangbyte.light.system.api.user;

import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.system.api.user.param.UserResourcesParam;
import io.github.jiangbyte.light.system.api.user.result.UserResourcesResult;

/**
 * 用户资源树 HTTP 契约。
 */
public interface IUserResourceApi {

    /**
     * 用户-用户资源树（user_id 缺省取当前登录人；仅允许查询本人）。
     */
    Result<UserResourcesResult> resources(UserResourcesParam query);
}
