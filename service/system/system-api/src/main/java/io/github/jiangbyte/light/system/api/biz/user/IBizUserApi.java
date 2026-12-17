package io.github.jiangbyte.light.system.api.biz.user;

import io.github.jiangbyte.light.system.api.biz.user.param.BizUserCreateParam;
import io.github.jiangbyte.light.system.api.biz.user.param.BizUserDetailParam;
import io.github.jiangbyte.light.system.api.biz.user.result.BizUserResult;
import io.github.jiangbyte.light.system.api.biz.user.param.BizUserPageParam;
import io.github.jiangbyte.light.system.api.biz.user.param.BizUserUnlockParam;
import io.github.jiangbyte.light.system.api.biz.user.param.BizUserUpdateParam;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdsParam;

/**
 * 门户用户管理 HTTP 契约。
 */
public interface IBizUserApi {

    /**
     * 门户用户-创建。
     */
    ApiResponse<Void> create(BizUserCreateParam req);

    /**
     * 门户用户-删除。
     */
    ApiResponse<Void> delete(IdsParam req);

    /**
     * 门户用户-详情。
     */
    ApiResponse<BizUserResult> detail(BizUserDetailParam query);

    /**
     * 门户用户-分页列表。
     */
    ApiResponse<PageResult<BizUserResult>> page(BizUserPageParam query);

    /**
     * 门户用户-解锁。
     */
    ApiResponse<Void> unlock(BizUserUnlockParam req);

    /**
     * 门户用户-更新。
     */
    ApiResponse<Void> update(BizUserUpdateParam req);
}
