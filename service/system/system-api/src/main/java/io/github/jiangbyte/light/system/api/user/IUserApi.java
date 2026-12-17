package io.github.jiangbyte.light.system.api.user;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdsParam;
import io.github.jiangbyte.light.system.api.user.param.UserCreateParam;
import io.github.jiangbyte.light.system.api.user.param.UserDetailParam;
import io.github.jiangbyte.light.system.api.user.result.UserResult;
import io.github.jiangbyte.light.system.api.user.param.UserPageParam;
import io.github.jiangbyte.light.system.api.user.param.UserUnlockParam;
import io.github.jiangbyte.light.system.api.user.param.UserUpdateParam;

/**
 * 系统用户管理 HTTP 契约。
 */
public interface IUserApi {

    /**
     * 用户-创建。
     */
    ApiResponse<Void> create(UserCreateParam req);

    /**
     * 用户-删除（需二次确认）。
     */
    ApiResponse<Void> delete(IdsParam req);

    /**
     * 用户-详情。
     */
    ApiResponse<UserResult> detail(UserDetailParam query);

    /**
     * 用户-分页列表。
     */
    ApiResponse<Page<UserResult>> page(UserPageParam query, Page<UserResult> page);

    /**
     * 用户-解锁。
     */
    ApiResponse<Void> unlock(UserUnlockParam req);

    /**
     * 用户-更新。
     */
    ApiResponse<Void> update(UserUpdateParam req);
}
