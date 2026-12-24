package io.github.jiangbyte.light.portal.domain.dict.adapter.repository;

import io.github.jiangbyte.light.portal.domain.dict.model.entity.DictEntity;

import java.util.List;

/**
 * 字典仓储端口（门户只读）。
 */
public interface IDictRepository {

    /** 按编码取启用项（parent_id>0 且 status=1，sort/createdAt 升序）。 */
    List<DictEntity> listEnabledItemsByCode(String dictCode);
}
