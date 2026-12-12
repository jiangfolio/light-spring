package io.github.jiangbyte.light.system.domain.dict.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.domain.dict.adapter.repository.IDictRepository;
import io.github.jiangbyte.light.system.domain.dict.model.entity.DictEntity;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAuditPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.types.page.PageQuery;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.util.IdUtil;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 字典领域服务实现：类型/项行区分、编码与取值唯一、子项约束及字典维护用例。
 */
@Service
@RequiredArgsConstructor
public class DictService implements IDictService {

    private final IDictRepository repository;
    private final IAuditPort audit;
    private final ICurrentUserPort currentUser;

    @Override
    public void assertTypeRow(DictEntity row) {
        if (row == null || row.getParentId() == null || row.getParentId() != 0) {
            throw BizException.of(404, "字典不存在");
        }
    }

    @Override
    public void assertItemRow(DictEntity row) {
        if (row == null || row.getParentId() == null || row.getParentId() == 0) {
            throw BizException.of(404, "字典不存在");
        }
    }

    @Override
    public void assertCodeFree(String code, Long selfId) {
        DictEntity exist = repository.findTypeByDictCode(code);
        if (exist != null && (selfId == null || !exist.getId().equals(selfId))) {
            throw BizException.badRequest("字典编码已存在");
        }
    }

    @Override
    public void assertValueFree(String dictCode, String value, Long selfId) {
        DictEntity exist = repository.findByDictCodeAndValue(dictCode, value);
        if (exist != null && (selfId == null || !exist.getId().equals(selfId))) {
            throw BizException.badRequest("字典取值已存在");
        }
    }

    @Override
    public void assertNoChildren(List<Long> ids) {
        if (repository.countChildren(ids) > 0) {
            throw BizException.badRequest("字典存在子项，无法删除");
        }
    }

    @Override
    public List<DictEntity> listEnabledItems(String dictCode) {
        // 1. 入参校验
        if (StrUtil.isBlank(dictCode)) {
            throw BizException.badRequest("dict_code 不能为空");
        }
        // 2. 取启用项（parentId>0 表示项行）
        return repository.listEnabledItemsByCode(dictCode.trim());
    }

    @Override
    public DictEntity createType(
            String dictCode, String label, String sort, String status, String remark) {
        // 1. 校验编码未被其他类型占用
        String code = dictCode.trim();
        assertCodeFree(code, null);
        // 2. 落库（类型行 value 固定空串）
        long operator = currentUser.userId();
        DictEntity type = new DictEntity();
        type.setParentId(0L);
        type.setDictCode(code);
        type.setLabel(label.trim());
        type.setValue("");
        type.setSort(IdUtil.toInt(sort, "sort", 0));
        type.setStatus(IdUtil.toInt(status, "status", 1));
        type.setRemark(StrUtil.blankToDefault(remark, ""));
        type.setCreatedBy(operator);
        type.setUpdatedBy(operator);
        repository.insert(type);
        return type;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTypes(List<String> rawIds) {
        // 1. 去重 + 上限 100
        List<Long> ids =
                new ArrayList<>(new LinkedHashSet<>(IdUtil.parseIds(rawIds, Integer.MAX_VALUE)));
        if (ids.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        if (ids.size() > 100) {
            throw BizException.badRequest("单次最多处理 100 条");
        }
        // 2. 全量校验存在且均为类型行
        List<DictEntity> types = repository.findByIds(ids);
        if (types.size() != ids.size()) {
            throw BizException.of(404, "字典不存在");
        }
        for (DictEntity type : types) {
            if (type.getParentId() == null || type.getParentId() != 0) {
                throw BizException.badRequest("目标不是字典类型");
            }
        }
        // 3. 存在子项则拒绝
        assertNoChildren(ids);
        // 4. 删除类型行
        repository.deleteByIds(ids);
        audit.setSummary("删除字典类型");
    }

    @Override
    public DictEntity getType(String id) {
        // 1. 存在性校验（且必须是类型行）
        long idValue = IdUtil.requireLong(id, "id");
        DictEntity type = repository.findById(idValue);
        assertTypeRow(type);
        return type;
    }

    @Override
    public PageResult<DictEntity> pageTypes(
            String page, String pageSize, String dictCode, String label, String status) {
        // 1. 解析分页参数
        PageQuery.ResolvedPage resolved = PageQuery.of(page, pageSize);
        // 2. 分页查询（仅类型行）
        Integer statusValue =
                StrUtil.isBlank(status) ? null : IdUtil.toInt(status, "status", 1);
        return repository.pageTypes(
                resolved.page(), resolved.pageSize(), dictCode, label, statusValue);
    }

    @Override
    public void updateType(
            String id, String label, String sort, String status, String remark) {
        // 1. 存在性校验（且必须是类型行）
        long idValue = IdUtil.requireLong(id, "id");
        DictEntity exist = repository.findById(idValue);
        assertTypeRow(exist);
        // 2. 按需更新
        DictEntity patch = new DictEntity();
        patch.setId(idValue);
        patch.setLabel(StrUtil.blankToDefault(label, null));
        patch.setSort(StrUtil.isBlank(sort) ? null : IdUtil.toInt(sort, "sort", 0));
        patch.setStatus(
                StrUtil.isBlank(status) ? null : IdUtil.toInt(status, "status", 1));
        patch.setRemark(StrUtil.blankToDefault(remark, null));
        patch.setUpdatedBy(currentUser.userId());
        repository.updateById(patch);
    }

    @Override
    public DictEntity createItem(
            String parentId,
            String label,
            String value,
            String sort,
            String status,
            String remark) {
        // 1. 校验父类型存在（必须是类型行）
        long parentIdValue = IdUtil.requireLong(parentId, "parent_id");
        DictEntity type = repository.findById(parentIdValue);
        if (type == null || type.getParentId() == null || type.getParentId() != 0) {
            throw BizException.badRequest("字典类型不存在");
        }
        // 2. 同编码下取值唯一
        String valueTrim = value.trim();
        assertValueFree(type.getDictCode(), valueTrim, null);
        // 3. 落库（dictCode 冗余父编码）
        long operator = currentUser.userId();
        DictEntity item = new DictEntity();
        item.setParentId(parentIdValue);
        item.setDictCode(type.getDictCode());
        item.setLabel(label.trim());
        item.setValue(valueTrim);
        item.setSort(IdUtil.toInt(sort, "sort", 0));
        item.setStatus(IdUtil.toInt(status, "status", 1));
        item.setRemark(StrUtil.blankToDefault(remark, ""));
        item.setCreatedBy(operator);
        item.setUpdatedBy(operator);
        repository.insert(item);
        audit.setSummary(
                "创建字典项「"
                        + (StrUtil.isBlank(item.getLabel()) ? valueTrim : item.getLabel())
                        + "」");
        return item;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(List<String> rawIds) {
        // 1. 去重 + 上限校验
        List<Long> ids =
                new ArrayList<>(new LinkedHashSet<>(IdUtil.parseIds(rawIds, Integer.MAX_VALUE)));
        if (ids.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        if (ids.size() > 100) {
            throw BizException.badRequest("单次最多处理 100 条");
        }
        // 2. 校验存在且均为项行
        List<DictEntity> items = repository.findByIds(ids);
        if (items.size() != ids.size()) {
            throw BizException.of(404, "字典不存在");
        }
        for (DictEntity item : items) {
            if (item.getParentId() == null || item.getParentId() == 0) {
                throw BizException.badRequest("目标不是字典项");
            }
        }
        // 3. 分批删除
        repository.deleteByIds(ids);
        audit.setSummary("删除字典项");
    }

    @Override
    public DictEntity getItem(String id) {
        // 1. 存在性校验（且必须是项行）
        long idValue = IdUtil.requireLong(id, "id");
        DictEntity item = repository.findById(idValue);
        assertItemRow(item);
        return item;
    }

    @Override
    public PageResult<DictEntity> pageItems(
            String page,
            String pageSize,
            String parentId,
            String label,
            String value,
            String status) {
        // 1. parentId 必填校验
        if (StrUtil.isBlank(parentId)) {
            throw BizException.badRequest("parent_id 不能为空");
        }
        long parentIdValue = IdUtil.requireLong(parentId, "parent_id");
        // 2. 上级必须存在且为类型行
        DictEntity parent = repository.findById(parentIdValue);
        if (parent == null) {
            throw BizException.badRequest("上级字典不存在");
        }
        if (parent.getParentId() == null || parent.getParentId() != 0) {
            throw BizException.badRequest("parent_id 必须是字典类型");
        }
        // 3. 分页查询
        PageQuery.ResolvedPage resolved = PageQuery.of(page, pageSize);
        Integer statusValue =
                StrUtil.isBlank(status) ? null : IdUtil.toInt(status, "status", 1);
        return repository.pageItems(
                resolved.page(),
                resolved.pageSize(),
                parentIdValue,
                label,
                value,
                statusValue);
    }

    @Override
    public void updateItem(
            String id,
            String label,
            String value,
            String sort,
            String status,
            String remark) {
        // 1. 存在性校验（必须是项行）
        long idValue = IdUtil.requireLong(id, "id");
        DictEntity exist = repository.findById(idValue);
        assertItemRow(exist);
        // 2. 取值变更时校验唯一
        if (StrUtil.isNotBlank(value) && !exist.getValue().equals(value.trim())) {
            assertValueFree(exist.getDictCode(), value.trim(), idValue);
        }
        // 3. 按需更新
        DictEntity patch = new DictEntity();
        patch.setId(idValue);
        patch.setLabel(StrUtil.blankToDefault(label, null));
        patch.setValue(StrUtil.blankToDefault(value, null));
        patch.setSort(StrUtil.isBlank(sort) ? null : IdUtil.toInt(sort, "sort", 0));
        patch.setStatus(
                StrUtil.isBlank(status) ? null : IdUtil.toInt(status, "status", 1));
        patch.setRemark(StrUtil.blankToDefault(remark, null));
        patch.setUpdatedBy(currentUser.userId());
        repository.updateById(patch);
        audit.setSummary("更新字典项");
    }
}
