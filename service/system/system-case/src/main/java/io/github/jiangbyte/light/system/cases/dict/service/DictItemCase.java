package io.github.jiangbyte.light.system.cases.dict.service;

import io.github.jiangbyte.light.system.domain.dict.model.entity.DictEntity;
import io.github.jiangbyte.light.system.domain.dict.service.IDictService;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 字典项管理用例：直接委托领域服务。
 */
@Service
@RequiredArgsConstructor
public class DictItemCase implements IDictItemCase {

    private final IDictService dictService;

    @Override
    public void createItem(
            Long parentId,
            String label,
            String value,
            Integer sort,
            Integer status,
            String remark) {
        dictService.createItem(parentId, label, value, sort, status, remark);
    }

    @Override
    public void deleteItems(List<Long> ids) {
        dictService.deleteItems(ids);
    }

    @Override
    public DictEntity getItem(Long id) {
        return dictService.getItem(id);
    }

    @Override
    public PageResult<DictEntity> pageItems(
            Long page,
            Long pageSize,
            Long parentId,
            String label,
            String value,
            Integer status) {
        return dictService.pageItems(page, pageSize, parentId, label, value, status);
    }

    @Override
    public void updateItem(
            Long id, String label, String value, Integer sort, Integer status, String remark) {
        dictService.updateItem(id, label, value, sort, status, remark);
    }
}