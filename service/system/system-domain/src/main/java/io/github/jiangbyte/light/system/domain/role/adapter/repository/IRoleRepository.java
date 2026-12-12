package io.github.jiangbyte.light.system.domain.role.adapter.repository;

import io.github.jiangbyte.light.system.domain.role.model.entity.RoleEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;
import java.util.Map;

/**
 * 角色仓储端口：角色 CRUD、资源/部门绑定与批量查询。
 */
public interface IRoleRepository {

    /** 新增角色，返回自增主键。 */
    long save(RoleEntity role);

    RoleEntity findById(long id);

    /** 按 ID 批量查（分片）。 */
    List<RoleEntity> findByIds(List<Long> ids);

    /** 按编码查角色（用于编码唯一性校验）。 */
    RoleEntity findByCode(String code);

    /** 分页查询。 */
    PageResult<RoleEntity> page(
            long page, long pageSize, String name, String code, Integer status);

    /** 按 ID 更新传入的非空字段。 */
    void updateById(RoleEntity patch);

    /** 按 ID 批量删除（分片）。 */
    void deleteByIds(List<Long> ids);

    /** 是否存在仍绑定这些角色的用户。 */
    boolean existsUserBinding(List<Long> roleIds);

    /** 指定部门 ID 中实际存在的数量。 */
    long countExistingOrgs(List<Long> orgIds);

    /** 资源 ID 中实际存在的数量。 */
    long countExistingResources(List<Long> resourceIds);

    /** 批量取角色的指定部门（角色 → 部门 ID）。 */
    Map<Long, List<Long>> findOrgIdsByRoleIds(List<Long> roleIds);

    /** 批量取角色已绑资源（角色 → 资源 ID）。 */
    Map<Long, List<Long>> findResourceIdsByRoleIds(List<Long> roleIds);

    /** 全量替换角色的指定部门绑定。 */
    void replaceOrgBindings(long roleId, List<Long> orgIds, long operator);

    /** 清空角色的指定部门绑定。 */
    void clearOrgBindings(long roleId);

    /** 按角色批量清理部门绑定。 */
    void deleteOrgBindingsByRoleIds(List<Long> roleIds);

    /** 幂等绑定资源，资源类型取快照。 */
    void bindResources(long roleId, List<Long> resourceIds, long operator);

    /** 按角色与资源集合解绑。 */
    void unbindResources(long roleId, List<Long> resourceIds);

    /** 按角色批量清理资源绑定。 */
    void deleteResourceBindingsByRoleIds(List<Long> roleIds);
}
