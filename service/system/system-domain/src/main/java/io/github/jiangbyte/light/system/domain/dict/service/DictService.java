package io.github.jiangbyte.light.system.domain.dict.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.domain.dict.adapter.repository.IDictRepository;
import io.github.jiangbyte.light.system.domain.dict.model.entity.DictEntity;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAuditPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.types.page.PageParam;
import io.github.jiangbyte.light.types.page.PageResult;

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
    public void createType(
            String dictCode, String label, Integer sort, Integer status, String remark) {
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
        type.setSort(sort != null ? sort : 0);
        type.setStatus(status != null ? status : 1);
        type.setRemark(StrUtil.blankToDefault(remark, ""));
        type.setCreatedBy(operator);
        type.setUpdatedBy(operator);
        repository.insert(type);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTypes(List<Long> ids) {
        // 1. 去重 + 上限 100
        List<Long> distinct = ids.stream().distinct().toList();
        if (distinct.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        if (distinct.size() > 100) {
            throw BizException.badRequest("单次最多处理 100 条");
        }
        // 2. 全量校验存在且均为类型行
        List<DictEntity> types = repository.findByIds(distinct);
        if (types.size() != distinct.size()) {
            throw BizException.of(404, "字典不存在");
        }
        for (DictEntity type : types) {
            if (type.getParentId() == null || type.getParentId() != 0) {
                throw BizException.badRequest("目标不是字典类型");
            }
        }
        // 3. 存在子项则拒绝
        assertNoChildren(distinct);
        // 4. 删除类型行
        repository.deleteByIds(distinct);
        audit.setSummary("删除字典类型");
    }

    @Override
    public DictEntity getType(Long id) {
        // 1. 存在性校验（且必须是类型行）
        if (id == null || id <= 0) {
            throw BizException.of(404, "字典不存在");
        }
        DictEntity type = repository.findById(id);
        assertTypeRow(type);
        return type;
    }

    @Override
    public PageResult<DictEntity> pageTypes(
            Long page, Long pageSize, String dictCode, String label, Integer status) {
        // 1. 解析分页参数
        PageParam.ResolvedPage resolved = PageParam.of(page, pageSize);
        // 2. 分页查询（仅类型行）
        return repository.pageTypes(
                resolved.page(), resolved.pageSize(), dictCode, label, status);
    }

    @Override
    public void updateType(
            Long id, String label, Integer sort, Integer status, String remark) {
        // 1. 存在性校验（且必须是类型行）
        if (id == null || id <= 0) {
            throw BizException.of(404, "字典不存在");
        }
        DictEntity exist = repository.findById(id);
        assertTypeRow(exist);
        // 2. 按需更新
        DictEntity patch = new DictEntity();
        patch.setId(id);
        patch.setLabel(StrUtil.blankToDefault(label, null));
        patch.setSort(sort);
        patch.setStatus(status);
        patch.setRemark(StrUtil.blankToDefault(remark, null));
        patch.setUpdatedBy(currentUser.userId());
        repository.updateById(patch);
    }

    @Override
    public void createItem(
            Long parentId,
            String label,
            String value,
            Integer sort,
            Integer status,
            String remark) {
        // 1. 校验父类型存在（必须是类型行）
        if (parentId == null || parentId <= 0) {
            throw BizException.badRequest("字典类型不存在");
        }
        DictEntity type = repository.findById(parentId);
        if (type == null || type.getParentId() == null || type.getParentId() != 0) {
            throw BizException.badRequest("字典类型不存在");
        }
        // 2. 同编码下取值唯一
        String valueTrim = value.trim();
        assertValueFree(type.getDictCode(), valueTrim, null);
        // 3. 落库（dictCode 冗余父编码）
        long operator = currentUser.userId();
        DictEntity item = new DictEntity();
        item.setParentId(parentId);
        item.setDictCode(type.getDictCode());
        item.setLabel(label.trim());
        item.setValue(valueTrim);
        item.setSort(sort != null ? sort : 0);
        item.setStatus(status != null ? status : 1);
        item.setRemark(StrUtil.blankToDefault(remark, ""));
        item.setCreatedBy(operator);
        item.setUpdatedBy(operator);
        repository.insert(item);
        audit.setSummary(
                "创建字典项「"
                        + (StrUtil.isBlank(item.getLabel()) ? valueTrim : item.getLabel())
                        + "」");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(List<Long> ids) {
        // 1. 去重 + 上限校验
        List<Long> distinct = ids.stream().distinct().toList();
        if (distinct.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        if (distinct.size() > 100) {
            throw BizException.badRequest("单次最多处理 100 条");
        }
        // 2. 校验存在且均为项行
        List<DictEntity> items = repository.findByIds(distinct);
        if (items.size() != distinct.size()) {
            throw BizException.of(404, "字典不存在");
        }
        for (DictEntity item : items) {
            if (item.getParentId() == null || item.getParentId() == 0) {
                throw BizException.badRequest("目标不是字典项");
            }
        }
        // 3. 分批删除
        repository.deleteByIds(distinct);
        audit.setSummary("删除字典项");
    }

    @Override
    public DictEntity getItem(Long id) {
        // 1. 存在性校验（且必须是项行）
        if (id == null || id <= 0) {
            throw BizException.of(404, "字典不存在");
        }
        DictEntity item = repository.findById(id);
        assertItemRow(item);
        return item;
    }

    @Override
    public PageResult<DictEntity> pageItems(
            Long page,
            Long pageSize,
            Long parentId,
            String label,
            String value,
            Integer status) {
        // 1. parentId 必填校验
        if (parentId == null || parentId <= 0) {
            throw BizException.badRequest("parent_id 不能为空");
        }
        // 2. 上级必须存在且为类型行
        DictEntity parent = repository.findById(parentId);
        if (parent == null) {
            throw BizException.badRequest("上级字典不存在");
        }
        if (parent.getParentId() == null || parent.getParentId() != 0) {
            throw BizException.badRequest("parent_id 必须是字典类型");
        }
        // 3. 分页查询
        PageParam.ResolvedPage resolved = PageParam.of(page, pageSize);
        return repository.pageItems(
                resolved.page(),
                resolved.pageSize(),
                parentId,
                label,
                value,
                status);
    }

    @Override
    public void updateItem(
            Long id, String label, String value, Integer sort, Integer status, String remark) {
        // 1. 存在性校验（必须是项行）
        if (id == null || id <= 0) {
            throw BizException.of(404, "字典不存在");
        }
        DictEntity exist = repository.findById(id);
        assertItemRow(exist);
        // 2. 取值变更时校验唯一
        if (StrUtil.isNotBlank(value) && !exist.getValue().equals(value.trim())) {
            assertValueFree(exist.getDictCode(), value.trim(), id);
        }
        // 3. 按需更新
        DictEntity patch = new DictEntity();
        patch.setId(id);
        patch.setLabel(StrUtil.blankToDefault(label, null));
        patch.setValue(StrUtil.blankToDefault(value, null));
        patch.setSort(sort);
        patch.setStatus(status);
        patch.setRemark(StrUtil.blankToDefault(remark, null));
        patch.setUpdatedBy(currentUser.userId());
        repository.updateById(patch);
        audit.setSummary("更新字典项");
    }
}