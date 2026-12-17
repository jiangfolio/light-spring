package io.github.jiangbyte.light.system.cases.role.service;

import io.github.jiangbyte.light.system.api.role.param.RoleCreateParam;
import io.github.jiangbyte.light.system.api.role.param.RoleDetailParam;
import io.github.jiangbyte.light.system.api.role.result.RoleResult;
import io.github.jiangbyte.light.system.api.role.param.RolePageParam;
import io.github.jiangbyte.light.system.api.role.param.RoleUpdateParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.IdsParam;

/**
 * 角色管理用例接口。
 */
public interface IRoleCase {

    /**
     * 创建角色：编码唯一、数据范围合法；范围=4 时落指定部门。
     */
    void create(RoleCreateParam req);

    /**
     * 删除角色：需二次确认；仍有用户绑定时拒绝；级联清理资源与部门关联。
     */
    void delete(IdsParam req);

    /**
     * 角色详情（含部门与资源 ID 列表）。
     */
    RoleResult detail(RoleDetailParam query);

    /**
     * 角色分页列表（关联批量补齐）。
     */
    Page<RoleResult> page(Page<?> page, RolePageParam query);

    /**
     * 更新角色：编码不可撞车；数据范围与指定部门联动。
     */
    void update(RoleUpdateParam req);
}
