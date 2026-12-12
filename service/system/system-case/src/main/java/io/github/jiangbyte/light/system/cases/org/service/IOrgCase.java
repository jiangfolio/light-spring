package io.github.jiangbyte.light.system.cases.org.service;

import io.github.jiangbyte.light.system.domain.org.model.entity.OrgEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

/**
 * 组织管理用例（薄用例：直接委托领域服务）。
 */
public interface IOrgCase {

    /** 创建组织。 */
    OrgEntity create(
            String parentId, String name, String code, String sort, String status);

    /** 批量删除组织。 */
    void delete(List<String> ids);

    /** 组织详情。 */
    OrgEntity detail(String id);

    /** 组织分页列表。 */
    PageResult<OrgEntity> page(
            String page, String pageSize, String name, String code, String status);

    /** 组织树形扁平结果。 */
    List<OrgEntity> tree(String name, String code, String status);

    /** 更新组织。 */
    void update(
            String id,
            String parentId,
            String name,
            String code,
            String sort,
            String status);
}
