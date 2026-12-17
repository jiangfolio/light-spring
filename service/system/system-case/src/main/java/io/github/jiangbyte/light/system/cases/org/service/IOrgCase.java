package io.github.jiangbyte.light.system.cases.org.service;

import io.github.jiangbyte.light.system.domain.org.model.entity.OrgEntity;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * 组织管理用例（薄用例：直接委托领域服务）。
 */
public interface IOrgCase {

    /** 创建组织。 */
    OrgEntity create(
            Long parentId, String name, String code, Integer sort, Integer status);

    /** 批量删除组织。 */
    void delete(List<Long> ids);

    /** 组织详情。 */
    OrgEntity detail(Long id);

    /** 组织分页列表。 */
    Page<OrgEntity> page(Page<?> page, String name, String code, Integer status);

    /** 组织树形扁平结果。 */
    List<OrgEntity> tree(String name, String code, Integer status);

    /** 更新组织。 */
    void update(
            Long id,
            Long parentId,
            String name,
            String code,
            Integer sort,
            Integer status);
}
