package io.github.jiangbyte.light.system.api.role;

import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;
import io.github.jiangbyte.light.system.api.role.dto.RoleCreateReq;
import io.github.jiangbyte.light.system.api.role.dto.RoleDetailQuery;
import io.github.jiangbyte.light.system.api.role.dto.RoleItem;
import io.github.jiangbyte.light.system.api.role.dto.RolePageQuery;
import io.github.jiangbyte.light.system.api.role.dto.RoleUpdateReq;

/**
 * 角色管理 HTTP 契约。
 */
public interface IRoleApi {

    /**
     * 角色-创建。
     */
    ApiResponse<IdResp> create(RoleCreateReq req);

    /**
     * 角色-删除。
     */
    ApiResponse<Void> delete(IdsReq req);

    /**
     * 角色-详情。
     */
    ApiResponse<RoleItem> detail(RoleDetailQuery query);

    /**
     * 角色-分页列表。
     */
    ApiResponse<PageResult<RoleItem>> page(RolePageQuery query);

    /**
     * 角色-更新。
     */
    ApiResponse<Void> update(RoleUpdateReq req);
}
