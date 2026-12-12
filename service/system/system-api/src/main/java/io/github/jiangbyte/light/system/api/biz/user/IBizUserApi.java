package io.github.jiangbyte.light.system.api.biz.user;

import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserCreateReq;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserDetailQuery;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserItem;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserPageQuery;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserUnlockReq;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserUpdateReq;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;

/**
 * 门户用户管理 HTTP 契约。
 */
public interface IBizUserApi {

    /**
     * 门户用户-创建。
     */
    ApiResponse<IdResp> create(BizUserCreateReq req);

    /**
     * 门户用户-删除。
     */
    ApiResponse<Void> delete(IdsReq req);

    /**
     * 门户用户-详情。
     */
    ApiResponse<BizUserItem> detail(BizUserDetailQuery query);

    /**
     * 门户用户-分页列表。
     */
    ApiResponse<PageResult<BizUserItem>> page(BizUserPageQuery query);

    /**
     * 门户用户-解锁。
     */
    ApiResponse<Void> unlock(BizUserUnlockReq req);

    /**
     * 门户用户-更新。
     */
    ApiResponse<Void> update(BizUserUpdateReq req);
}
