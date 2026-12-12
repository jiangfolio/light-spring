package io.github.jiangbyte.light.system.cases.dict.service;

import io.github.jiangbyte.light.system.domain.dict.model.entity.DictEntity;
import io.github.jiangbyte.light.system.domain.dict.service.IDictService;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 字典选项用例：直接委托领域服务。
 */
@Service
@RequiredArgsConstructor
public class DictCodeCase implements IDictCodeCase {

    private final IDictService dictService;

    @Override
    public List<DictEntity> listEnabledItems(String dictCode) {
        return dictService.listEnabledItems(dictCode);
    }
}
