package io.github.jiangbyte.light.system.api.user;

import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;
import io.github.jiangbyte.light.system.api.user.dto.UserCreateReq;
import io.github.jiangbyte.light.system.api.user.dto.UserDetailQuery;
import io.github.jiangbyte.light.system.api.user.dto.UserItem;
import io.github.jiangbyte.light.system.api.user.dto.UserPageQuery;
import io.github.jiangbyte.light.system.api.user.dto.UserUnlockReq;
import io.github.jiangbyte.light.system.api.user.dto.UserUpdateReq;

/**
 * 系统用户管理 HTTP 契约。
 */
public interface IUserApi {

    /**
     * 用户-创建。
     */
    ApiResponse<IdResp> create(UserCreateReq req);

    /**
     * 用户-删除（需二次确认）。
     */
    ApiResponse<Void> delete(IdsReq req);

    /**
     * 用户-详情。
     */
    ApiResponse<UserItem> detail(UserDetailQuery query);

    /**
     * 用户-分页列表。
     */
    ApiResponse<PageResult<UserItem>> page(UserPageQuery query);

    /**
     * 用户-解锁。
     */
    ApiResponse<Void> unlock(UserUnlockReq req);

    /**
     * 用户-更新。
     */
    ApiResponse<Void> update(UserUpdateReq req);
}
