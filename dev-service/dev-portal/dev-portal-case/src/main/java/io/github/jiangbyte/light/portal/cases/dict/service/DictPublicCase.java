package io.github.jiangbyte.light.portal.cases.dict.service;

import io.github.jiangbyte.light.portal.domain.dict.model.entity.DictEntity;
import io.github.jiangbyte.light.portal.domain.dict.service.IDictService;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 门户字典用例：委托领域服务查询启用项。
 */
@Service
@RequiredArgsConstructor
public class DictPublicCase implements IDictPublicCase {

    private final IDictService domainService;

    /**
     * 按编码取启用项（parent_id>0 且 status=1，sort/createdAt 升序）。
     */
    @Override
    public List<DictEntity> listEnabledByCode(String dictCode) {
        return domainService.listEnabledByCode(dictCode);
    }
}
