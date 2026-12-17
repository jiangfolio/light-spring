package io.github.jiangbyte.light.system.api.role;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdsParam;
import io.github.jiangbyte.light.system.api.role.param.RoleCreateParam;
import io.github.jiangbyte.light.system.api.role.param.RoleDetailParam;
import io.github.jiangbyte.light.system.api.role.result.RoleResult;
import io.github.jiangbyte.light.system.api.role.param.RolePageParam;
import io.github.jiangbyte.light.system.api.role.param.RoleUpdateParam;

/**
 * 角色管理 HTTP 契约。
 */
public interface IRoleApi {

    /**
     * 角色-创建。
     */
    ApiResponse<Void> create(RoleCreateParam req);

    /**
     * 角色-删除。
     */
    ApiResponse<Void> delete(IdsParam req);

    /**
     * 角色-详情。
     */
    ApiResponse<RoleResult> detail(RoleDetailParam query);

    /**
     * 角色-分页列表。
     */
    ApiResponse<Page<RoleResult>> page(RolePageParam query, Page<RoleResult> page);

    /**
     * 角色-更新。
     */
    ApiResponse<Void> update(RoleUpdateParam req);
}
