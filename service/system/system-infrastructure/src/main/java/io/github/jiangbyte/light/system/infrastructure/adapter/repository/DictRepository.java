package io.github.jiangbyte.light.system.infrastructure.adapter.repository;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.system.domain.dict.adapter.repository.IDictRepository;
import io.github.jiangbyte.light.system.domain.dict.model.entity.DictEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.dict.SysDictMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.dict.po.SysDict;
import io.github.jiangbyte.light.types.page.PageResult;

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

    private static final int CHUNK = 500;

    private final SysDictMapper mapper;

    @Override
    public DictEntity findById(long id) {
        SysDict po = mapper.selectById(id);
        return po == null ? null : BeanUtil.toBean(po, DictEntity.class);
    }

    @Override
    public List<DictEntity> findByIds(List<Long> ids) {
        List<DictEntity> result = new ArrayList<>();
        for (int i = 0; i < ids.size(); i += CHUNK) {
            mapper.selectByIds(ids.subList(i, Math.min(i + CHUNK, ids.size())))
                    .forEach(po -> result.add(BeanUtil.toBean(po, DictEntity.class)));
        }
        return result;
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
        for (int i = 0; i < ids.size(); i += CHUNK) {
            mapper.deleteByIds(ids.subList(i, Math.min(i + CHUNK, ids.size())));
        }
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
        Long count = mapper.selectCount(new LambdaQueryWrapper<SysDict>().in(SysDict::getParentId, parentIds));
        return count == null ? 0L : count;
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
    public PageResult<DictEntity> pageTypes(
            long page, long pageSize, String dictCode, String label, Integer status) {
        LambdaQueryWrapper<SysDict> wrapper =
                new LambdaQueryWrapper<SysDict>()
                        .eq(SysDict::getParentId, 0)
                        .eq(StrUtil.isNotBlank(dictCode), SysDict::getDictCode, dictCode)
                        .like(StrUtil.isNotBlank(label), SysDict::getLabel, label)
                        .eq(status != null, SysDict::getStatus, status)
                        .orderByAsc(SysDict::getSort)
                        .orderByDesc(SysDict::getCreatedAt);
        return page(wrapper, page, pageSize);
    }

    @Override
    public PageResult<DictEntity> pageItems(
            long page, long pageSize, long parentId, String label, String value, Integer status) {
        LambdaQueryWrapper<SysDict> wrapper =
                new LambdaQueryWrapper<SysDict>()
                        .eq(SysDict::getParentId, parentId)
                        .like(StrUtil.isNotBlank(label), SysDict::getLabel, label)
                        .eq(StrUtil.isNotBlank(value), SysDict::getValue, value)
                        .eq(status != null, SysDict::getStatus, status)
                        .orderByAsc(SysDict::getSort)
                        .orderByDesc(SysDict::getCreatedAt);
        return page(wrapper, page, pageSize);
    }

    private PageResult<DictEntity> page(
            LambdaQueryWrapper<SysDict> wrapper, long page, long pageSize) {
        Page<SysDict> result = mapper.selectPage(new Page<>(page, pageSize), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(po -> BeanUtil.toBean(po, DictEntity.class)).toList(),
                page,
                pageSize,
                result.getTotal());
    }
}
