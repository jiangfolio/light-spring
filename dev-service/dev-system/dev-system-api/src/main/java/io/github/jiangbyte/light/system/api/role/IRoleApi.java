package io.github.jiangbyte.light.system.api.role;

import io.github.jiangbyte.light.shared.core.response.IdParam;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.shared.core.response.IdsParam;
import io.github.jiangbyte.light.system.api.role.param.RoleCreateParam;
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
    Result<Void> create(RoleCreateParam req);

    /**
     * 角色-删除。
     */
    Result<Void> delete(IdsParam req);

    /**
     * 角色-详情。
     */
    Result<RoleResult> detail(IdParam query);

    /**
     * 角色-分页列表。
     */
    Result<Page<RoleResult>> page(RolePageParam query, Page<RoleResult> page);

    /**
     * 角色-更新。
     */
    Result<Void> update(RoleUpdateParam req);
}
