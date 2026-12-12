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
    public DictEntity createItem(
            String parentId,
            String label,
            String value,
            String sort,
            String status,
            String remark) {
        return dictService.createItem(parentId, label, value, sort, status, remark);
    }

    @Override
    public void deleteItems(List<String> ids) {
        dictService.deleteItems(ids);
    }

    @Override
    public DictEntity getItem(String id) {
        return dictService.getItem(id);
    }

    @Override
    public PageResult<DictEntity> pageItems(
            String page,
            String pageSize,
            String parentId,
            String label,
            String value,
            String status) {
        return dictService.pageItems(page, pageSize, parentId, label, value, status);
    }

    @Override
    public void updateItem(
            String id, String label, String value, String sort, String status, String remark) {
        dictService.updateItem(id, label, value, sort, status, remark);
    }
}
