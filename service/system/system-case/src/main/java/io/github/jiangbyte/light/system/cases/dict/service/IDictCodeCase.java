package io.github.jiangbyte.light.system.cases.dict.service;

import io.github.jiangbyte.light.system.domain.dict.model.entity.DictEntity;

import java.util.List;

/**
 * 字典选项用例（薄用例：直接委托领域服务）。
 */
public interface IDictCodeCase {

    /** 按字典编码取启用项列表（下拉 / 枚举选项场景）。 */
    List<DictEntity> listEnabledItems(String dictCode);
}
