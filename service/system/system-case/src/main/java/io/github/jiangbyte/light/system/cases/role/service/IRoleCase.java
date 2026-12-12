package io.github.jiangbyte.light.system.cases.role.service;

import io.github.jiangbyte.light.system.api.role.dto.RoleCreateReq;
import io.github.jiangbyte.light.system.api.role.dto.RoleDetailQuery;
import io.github.jiangbyte.light.system.api.role.dto.RoleItem;
import io.github.jiangbyte.light.system.api.role.dto.RolePageQuery;
import io.github.jiangbyte.light.system.api.role.dto.RoleUpdateReq;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;

/**
 * 角色管理用例接口。
 */
public interface IRoleCase {

    /**
     * 创建角色：编码唯一、数据范围合法；范围=4 时落指定部门。
     */
    IdResp create(RoleCreateReq req);

    /**
     * 删除角色：需二次确认；仍有用户绑定时拒绝；级联清理资源与部门关联。
     */
    void delete(IdsReq req);

    /**
     * 角色详情（含部门与资源 ID 列表）。
     */
    RoleItem detail(RoleDetailQuery query);

    /**
     * 角色分页列表（关联批量补齐）。
     */
    PageResult<RoleItem> page(RolePageQuery query);

    /**
     * 更新角色：编码不可撞车；数据范围与指定部门联动。
     */
    void update(RoleUpdateReq req);
}
