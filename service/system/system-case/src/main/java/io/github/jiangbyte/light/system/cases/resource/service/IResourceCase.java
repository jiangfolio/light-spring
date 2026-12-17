package io.github.jiangbyte.light.system.cases.resource.service;

import io.github.jiangbyte.light.system.domain.resource.model.entity.ResourceEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

/**
 * 资源管理用例（薄用例：直接委托领域服务）。
 */
public interface IResourceCase {

    /** 创建资源，返回自增主键。 */
    long create(ResourceEntity resource);

    /** 更新资源。 */
    void update(ResourceEntity patch);

    /** 批量删除资源。 */
    void delete(List<Long> ids);

    /** 资源详情。 */
    ResourceEntity detail(long id);

    /** 资源列表。 */
    List<ResourceEntity> list(Long parentId, String type, String name, Integer status);

    /** 资源分页列表。 */
    PageResult<ResourceEntity> page(
            long page, long pageSize, String name, String type, Long parentId, Integer status);

    /** 资源树形扁平结果。 */
    List<ResourceEntity> tree(String name, String type, Integer status);
}
