package io.github.jiangbyte.light.system.domain.org.service;

import io.github.jiangbyte.light.system.domain.org.model.entity.OrgEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

/**
 * 组织领域服务：编码唯一、父级与树形不变量，以及组织管理用例。
 */
public interface IOrgService {

    /** 校验组织编码未被其他组织占用。 */
    void assertCodeFree(String code, Long selfId);

    /** 校验上级组织存在（0 表示根，直接放行）。 */
    void assertParentExists(long parentId);

    /** 校验父组织不能是自身。 */
    void assertParentNotSelf(long id, long parentId);

    /** 校验父组织不能是自身的后代（防成环）。 */
    void assertParentNotDescendant(long id, long parentId);

    /** 删除前校验：无子节点且无用户挂载。 */
    void assertDeletable(List<Long> ids);

    /** 创建组织：编码唯一、父级存在与数据范围校验后落库。 */
    OrgEntity create(
            String parentId, String name, String code, String sort, String status);

    /** 组织详情（缺失 404、数据范围校验）。 */
    OrgEntity detail(String id);

    /** 组织分页列表（数据范围过滤）。 */
    PageResult<OrgEntity> page(
            String page, String pageSize, String name, String code, String status);

    /** 组织树形扁平结果（数据范围过滤，树形组装由入站适配层完成）。 */
    List<OrgEntity> tree(String name, String code, String status);

    /** 更新组织：仅更新传入字段，维护编码与父级不变量。 */
    void update(
            String id,
            String parentId,
            String name,
            String code,
            String sort,
            String status);

    /** 批量删除组织：非空、存在性、数据范围与挂载校验。 */
    void delete(List<String> ids);
}
