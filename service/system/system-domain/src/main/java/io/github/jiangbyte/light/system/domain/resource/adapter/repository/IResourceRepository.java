package io.github.jiangbyte.light.system.domain.resource.adapter.repository;

import io.github.jiangbyte.light.system.domain.resource.model.entity.ResourceEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;
import java.util.Set;

/**
 * 资源仓储端口：领域只声明「要存什么/取什么」，实现落在 infrastructure。
 */
public interface IResourceRepository {

    /** 新增资源，返回自增主键。 */
    long save(ResourceEntity resource);

    ResourceEntity findById(long id);

    /** 按权限码查资源（用于权限码唯一性校验）。 */
    ResourceEntity findByPermCode(String permCode);

    /** 按 ID 批量查（分片）。 */
    List<ResourceEntity> findByIds(List<Long> ids);

    /** 收集某资源的全部后代 ID（逐层展开，不含根自身）。 */
    Set<Long> findDescendantIds(long rootId);

    /** 是否存在以给定资源为父节点的子资源（删除前校验）。 */
    boolean existsChildrenByParentIds(List<Long> parentIds);

    /** 资源全量查询（列表用）。 */
    List<ResourceEntity> list(Long parentId, String type, String name, Integer status);

    /** 资源分页查询。 */
    PageResult<ResourceEntity> page(
            long page, long pageSize, String name, String type, Long parentId, Integer status);

    /** 树形查询：type 为空时只取目录/菜单。 */
    List<ResourceEntity> findTree(String name, String type, Integer status);

    /** 按 ID 更新传入的非空字段。 */
    void updateById(ResourceEntity patch);

    /** 按 ID 批量删除（分片）。 */
    void deleteByIds(List<Long> ids);

    /** 级联清理角色-资源绑定（分片）。 */
    void deleteRoleBindingsByResourceIds(List<Long> ids);
}
