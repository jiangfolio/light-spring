package io.github.jiangbyte.light.system.cases.dict.service;

import io.github.jiangbyte.light.system.domain.dict.model.entity.DictEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

/**
 * 字典类型管理用例（薄用例：直接委托领域服务）。
 */
public interface IDictTypeCase {

    /** 创建字典类型。 */
    void createType(
            String dictCode, String label, Integer sort, Integer status, String remark);

    /** 删除字典类型。 */
    void deleteTypes(List<Long> ids);

    /** 字典类型详情。 */
    DictEntity getType(Long id);

    /** 字典类型分页列表。 */
    PageResult<DictEntity> pageTypes(
            Long page, Long pageSize, String dictCode, String label, Integer status);

    /** 更新字典类型。 */
    void updateType(Long id, String label, Integer sort, Integer status, String remark);
}