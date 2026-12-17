package io.github.jiangbyte.light.system.cases.dict.service;

import io.github.jiangbyte.light.system.domain.dict.model.entity.DictEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

/**
 * 字典项管理用例（薄用例：直接委托领域服务）。
 */
public interface IDictItemCase {

    /** 创建字典项。 */
    void createItem(
            Long parentId,
            String label,
            String value,
            Integer sort,
            Integer status,
            String remark);

    /** 删除字典项。 */
    void deleteItems(List<Long> ids);

    /** 字典项详情。 */
    DictEntity getItem(Long id);

    /** 字典项分页列表。 */
    PageResult<DictEntity> pageItems(
            Long page,
            Long pageSize,
            Long parentId,
            String label,
            String value,
            Integer status);

    /** 更新字典项。 */
    void updateItem(
            Long id, String label, String value, Integer sort, Integer status, String remark);
}