package io.github.jiangbyte.light.system.domain.dict.adapter.repository;

import io.github.jiangbyte.light.system.domain.dict.model.entity.DictEntity;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * 字典仓储端口。
 */
public interface IDictRepository {

    DictEntity findById(long id);

    List<DictEntity> findByIds(List<Long> ids);

    void insert(DictEntity dict);

    void updateById(DictEntity patch);

    void deleteByIds(List<Long> ids);

    /** 类型行按编码查（parent_id=0）。 */
    DictEntity findTypeByDictCode(String dictCode);

    /** 按编码 + 取值查任意行。 */
    DictEntity findByDictCodeAndValue(String dictCode, String value);

    /** 统计子项数量。 */
    long countChildren(List<Long> parentIds);

    /** 按编码取启用项（parent_id>0 且 status=1，sort/createdAt 升序）。 */
    List<DictEntity> listEnabledItemsByCode(String dictCode);

    Page<DictEntity> pageTypes(
            Page<?> page, String dictCode, String label, Integer status);

    Page<DictEntity> pageItems(
            Page<?> page, long parentId, String label, String value, Integer status);
}
