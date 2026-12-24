package io.github.jiangbyte.light.portal.domain.dict.service;

import io.github.jiangbyte.light.portal.domain.dict.model.entity.DictEntity;

import java.util.List;

/**
 * 字典领域服务：编码校验与启用项查询。
 */
public interface IDictService {

    String requireCode(String dictCode);

    /** 按编码取启用项（parent_id>0 且 status=1，sort/createdAt 升序）。 */
    List<DictEntity> listEnabledByCode(String dictCode);
}
