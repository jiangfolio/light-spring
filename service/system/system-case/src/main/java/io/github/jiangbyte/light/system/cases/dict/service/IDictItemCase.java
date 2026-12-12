package io.github.jiangbyte.light.system.cases.dict.service;

import io.github.jiangbyte.light.system.domain.dict.model.entity.DictEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

/**
 * 字典项管理用例（薄用例：直接委托领域服务）。
 */
public interface IDictItemCase {

    /** 创建字典项。 */
    DictEntity createItem(
            String parentId,
            String label,
            String value,
            String sort,
            String status,
            String remark);

    /** 删除字典项。 */
    void deleteItems(List<String> ids);

    /** 字典项详情。 */
    DictEntity getItem(String id);

    /** 字典项分页列表。 */
    PageResult<DictEntity> pageItems(
            String page,
            String pageSize,
            String parentId,
            String label,
            String value,
            String status);

    /** 更新字典项。 */
    void updateItem(
            String id, String label, String value, String sort, String status, String remark);
}
