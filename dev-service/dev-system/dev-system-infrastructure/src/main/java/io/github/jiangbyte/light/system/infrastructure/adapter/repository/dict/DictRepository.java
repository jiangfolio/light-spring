package io.github.jiangbyte.light.system.infrastructure.adapter.repository.dict;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.util.SafeIn;
import io.github.jiangbyte.light.system.domain.dict.adapter.repository.IDictRepository;
import io.github.jiangbyte.light.system.domain.dict.model.entity.DictEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.dict.SysDictMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.dict.po.SysDict;

import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 字典仓储实现。
 */
@Repository
@RequiredArgsConstructor
public class DictRepository implements IDictRepository {

    private final SysDictMapper mapper;

    @Override
    public DictEntity findById(long id) {
        SysDict po = mapper.selectById(id);
        return po == null ? null : BeanUtil.toBean(po, DictEntity.class);
    }

    @Override
    public List<DictEntity> findByIds(List<Long> ids) {
        return SafeIn.query(
                ids,
                chunk ->
                        mapper.selectByIds(chunk).stream()
                                .map(po -> BeanUtil.toBean(po, DictEntity.class))
                                .toList());
    }

    @Override
    public void insert(DictEntity dict) {
        SysDict po = BeanUtil.toBean(dict, SysDict.class);
        mapper.insert(po);
        dict.setId(po.getId());
    }

    @Override
    public void updateById(DictEntity patch) {
        mapper.updateById(BeanUtil.toBean(patch, SysDict.class));
    }

    @Override
    public void deleteByIds(List<Long> ids) {
        SafeIn.forEach(ids, mapper::deleteByIds);
    }

    @Override
    public DictEntity findTypeByDictCode(String dictCode) {
        SysDict po =
                mapper.selectOne(
                        new LambdaQueryWrapper<SysDict>()
                                .eq(SysDict::getDictCode, dictCode)
                                .eq(SysDict::getParentId, 0));
        return po == null ? null : BeanUtil.toBean(po, DictEntity.class);
    }

    @Override
    public DictEntity findByDictCodeAndValue(String dictCode, String value) {
        SysDict po =
                mapper.selectOne(
                        new LambdaQueryWrapper<SysDict>()
                                .eq(SysDict::getDictCode, dictCode)
                                .eq(SysDict::getValue, value));
        return po == null ? null : BeanUtil.toBean(po, DictEntity.class);
    }

    @Override
    public long countChildren(List<Long> parentIds) {
        return SafeIn.count(
                parentIds,
                chunk -> {
                    Long n =
                            mapper.selectCount(
                                    new LambdaQueryWrapper<SysDict>().in(SysDict::getParentId, chunk));
                    return n == null ? 0L : n;
                });
    }

    @Override
    public List<DictEntity> listEnabledItemsByCode(String dictCode) {
        return mapper
                .selectList(
                        new LambdaQueryWrapper<SysDict>()
                                .eq(SysDict::getDictCode, dictCode)
                                .gt(SysDict::getParentId, 0)
                                .eq(SysDict::getStatus, 1)
                                .orderByAsc(SysDict::getSort)
                                .orderByAsc(SysDict::getCreatedAt))
                .stream()
                .map(po -> BeanUtil.toBean(po, DictEntity.class))
                .toList();
    }

    @Override
    public Page<DictEntity> pageTypes(
            Page<?> page, String dictCode, String label, Integer status) {
        LambdaQueryWrapper<SysDict> wrapper =
                new LambdaQueryWrapper<SysDict>()
                        .eq(SysDict::getParentId, 0)
                        .eq(StrUtil.isNotBlank(dictCode), SysDict::getDictCode, dictCode)
                        .like(StrUtil.isNotBlank(label), SysDict::getLabel, label)
                        .eq(status != null, SysDict::getStatus, status)
                        .orderByAsc(SysDict::getSort)
                        .orderByDesc(SysDict::getCreatedAt);
        return page(wrapper, page);
    }

    @Override
    public Page<DictEntity> pageItems(
            Page<?> page, long parentId, String label, String value, Integer status) {
        LambdaQueryWrapper<SysDict> wrapper =
                new LambdaQueryWrapper<SysDict>()
                        .eq(SysDict::getParentId, parentId)
                        .like(StrUtil.isNotBlank(label), SysDict::getLabel, label)
                        .eq(StrUtil.isNotBlank(value), SysDict::getValue, value)
                        .eq(status != null, SysDict::getStatus, status)
                        .orderByAsc(SysDict::getSort)
                        .orderByDesc(SysDict::getCreatedAt);
        return page(wrapper, page);
    }

    private Page<DictEntity> page(
            LambdaQueryWrapper<SysDict> wrapper, Page<?> page) {
        Page<SysDict> result =
                mapper.selectPage(new Page<>(page.getCurrent(), page.getSize()), wrapper);
        Page target = BeanUtil.toBean(result, Page.class);
        target.setRecords(result.getRecords().stream().map(po -> BeanUtil.toBean(po, DictEntity.class)).toList());
        return target;
    }
}
