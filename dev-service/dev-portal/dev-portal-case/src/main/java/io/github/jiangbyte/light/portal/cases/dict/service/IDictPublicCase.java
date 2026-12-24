package io.github.jiangbyte.light.portal.cases.dict.service;

import io.github.jiangbyte.light.portal.domain.dict.model.entity.DictEntity;

import java.util.List;

/**
 * 门户字典用例契约（只读）。
 */
public interface IDictPublicCase {

    /**
     * 按编码取启用项（parent_id>0 且 status=1，sort/createdAt 升序）。
     */
    List<DictEntity> listEnabledByCode(String dictCode);
}
