package io.github.jiangbyte.light.system.domain.resource.service;

import io.github.jiangbyte.light.system.domain.resource.model.entity.ResourceEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

/**
 * 资源领域服务：类型 / 权限码 / 父级与树形不变量，以及资源管理用例。
 */
public interface IResourceService {

    /** 校验资源类型仅为 directory/menu/button。 */
    void assertType(String type);

    /** 按钮资源必须携带权限码。 */
    void assertButtonPermCode(String type, String permCode);

    /** 权限码格式（三段式）与全局唯一校验（空白跳过）。 */
    void assertPermCodeFree(String permCode, Long selfId);

    /** 校验父资源存在（0 表示根，直接放行）。 */
    void assertParentExists(long parentId);

    /** 更新父级校验：不能为自身、不能落入自己的子树、父级须存在。 */
    void assertParentMutable(long id, long parentId);

    /** 删除前校验：不能存在子节点。 */
    void assertDeletable(List<Long> ids);

    /** 创建资源：类型 / 父级 / 权限码校验后落库，返回自增主键。 */
    long create(ResourceEntity resource);

    /** 更新资源：仅写入非空字段，维护权限码与父级不变量。 */
    void update(ResourceEntity patch);

    /** 批量删除资源：非空校验、存在性与子节点校验，级联清理角色绑定。 */
    void delete(List<Long> ids);

    /** 资源详情（缺失 400）。 */
    ResourceEntity detail(long id);

    /** 资源列表（业务有界：全量资源规模可控）。 */
    List<ResourceEntity> list(Long parentId, String type, String name, Integer status);

    /** 资源分页列表。 */
    PageResult<ResourceEntity> page(
            long page, long pageSize, String name, String type, Long parentId, Integer status);

    /** 资源树形扁平结果（树形组装由入站适配层完成）。 */
    List<ResourceEntity> tree(String name, String type, Integer status);
}
