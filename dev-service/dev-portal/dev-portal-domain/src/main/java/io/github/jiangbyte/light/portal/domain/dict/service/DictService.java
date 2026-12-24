package io.github.jiangbyte.light.portal.domain.dict.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.portal.domain.dict.adapter.repository.IDictRepository;
import io.github.jiangbyte.light.portal.domain.dict.model.entity.DictEntity;
import io.github.jiangbyte.light.shared.core.exception.BizException;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 字典领域服务：编码校验与启用项查询。
 */
@Service
@RequiredArgsConstructor
public class DictService implements IDictService {

    private final IDictRepository repository;

    @Override
    public String requireCode(String dictCode) {
        if (StrUtil.isBlank(dictCode)) {
            throw BizException.badRequest("dict_code 不能为空");
        }
        return dictCode.trim();
    }

    /**
     * 按编码取启用项（parent_id>0 且 status=1，sort/createdAt 升序）。
     */
    @Override
    public List<DictEntity> listEnabledByCode(String dictCode) {
        return repository.listEnabledItemsByCode(requireCode(dictCode));
    }
}
