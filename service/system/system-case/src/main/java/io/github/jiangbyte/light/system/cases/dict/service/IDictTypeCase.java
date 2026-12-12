package io.github.jiangbyte.light.system.cases.dict.service;

import io.github.jiangbyte.light.system.domain.dict.model.entity.DictEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

/**
 * 字典类型管理用例（薄用例：直接委托领域服务）。
 */
public interface IDictTypeCase {

    /** 创建字典类型。 */
    DictEntity createType(
            String dictCode, String label, String sort, String status, String remark);

    /** 删除字典类型。 */
    void deleteTypes(List<String> ids);

    /** 字典类型详情。 */
    DictEntity getType(String id);

    /** 字典类型分页列表。 */
    PageResult<DictEntity> pageTypes(
            String page, String pageSize, String dictCode, String label, String status);

    /** 更新字典类型。 */
    void updateType(String id, String label, String sort, String status, String remark);
}
