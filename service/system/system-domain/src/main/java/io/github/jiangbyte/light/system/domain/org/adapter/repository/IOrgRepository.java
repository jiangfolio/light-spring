package io.github.jiangbyte.light.system.domain.org.adapter.repository;

import io.github.jiangbyte.light.system.domain.org.model.entity.OrgEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;
import java.util.Set;

/**
 * 组织仓储端口：领域只声明「要存什么/取什么」，实现落在 infrastructure。
 */
public interface IOrgRepository {

    /** 新增组织，返回自增主键。 */
    long save(OrgEntity org);

    OrgEntity findById(long id);

    /** 按编码查组织（用于编码唯一性校验）。 */
    OrgEntity findByCode(String code);

    /** 按 ID 批量查（分片）。 */
    List<OrgEntity> findByIds(List<Long> ids);

    /** 按 ID 批量删除（分片）。 */
    void deleteByIds(List<Long> ids);

    /** 收集某组织的全部后代 ID（逐层展开，不含根自身）。 */
    Set<Long> findDescendantIds(long rootId);

    /** 是否存在以给定组织为父节点的子组织。 */
    boolean existsChildrenByParentIds(List<Long> parentIds);

    /** 是否存在挂载在给定组织下的用户。 */
    boolean existsUsersByOrgIds(List<Long> orgIds);

    /** 操作者所属组织 ID（0 表示无组织）。 */
    long findUserOrgId(long userId);

    /**
     * 组织分页查询。
     *
     * @param visibleOrgIds 可见组织 ID 集合；{@code null} 表示不受数据范围限制，空集合表示无可见组织
     */
    PageResult<OrgEntity> page(
            long page,
            long pageSize,
            Set<Long> visibleOrgIds,
            String name,
            String code,
            Integer status);

    /**
     * 组织全量查询（树形列表用）。
     *
     * @param visibleOrgIds 可见组织 ID 集合；{@code null} 表示不受数据范围限制，空集合表示无可见组织
     */
    List<OrgEntity> list(Set<Long> visibleOrgIds, String name, String code, Integer status);

    /** 按 ID 更新传入的非空字段。 */
    void updateById(OrgEntity patch);
}
