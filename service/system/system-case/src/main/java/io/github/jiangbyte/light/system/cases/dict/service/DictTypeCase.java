package io.github.jiangbyte.light.system.cases.dict.service;

import io.github.jiangbyte.light.system.domain.dict.model.entity.DictEntity;
import io.github.jiangbyte.light.system.domain.dict.service.IDictService;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 字典类型管理用例：直接委托领域服务。
 */
@Service
@RequiredArgsConstructor
public class DictTypeCase implements IDictTypeCase {

    private final IDictService dictService;

    @Override
    public DictEntity createType(
            String dictCode, String label, String sort, String status, String remark) {
        return dictService.createType(dictCode, label, sort, status, remark);
    }

    @Override
    public void deleteTypes(List<String> ids) {
        dictService.deleteTypes(ids);
    }

    @Override
    public DictEntity getType(String id) {
        return dictService.getType(id);
    }

    @Override
    public PageResult<DictEntity> pageTypes(
            String page, String pageSize, String dictCode, String label, String status) {
        return dictService.pageTypes(page, pageSize, dictCode, label, status);
    }

    @Override
    public void updateType(String id, String label, String sort, String status, String remark) {
        dictService.updateType(id, label, sort, status, remark);
    }
}
