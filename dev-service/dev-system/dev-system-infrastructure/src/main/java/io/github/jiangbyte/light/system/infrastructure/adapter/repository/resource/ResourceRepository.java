package io.github.jiangbyte.light.system.infrastructure.adapter.repository.resource;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.util.SafeIn;
import io.github.jiangbyte.light.system.domain.resource.adapter.repository.IResourceRepository;
import io.github.jiangbyte.light.system.domain.resource.model.entity.ResourceEntity;
import io.github.jiangbyte.light.system.domain.resource.enums.ResourceType;
import io.github.jiangbyte.light.system.infrastructure.dao.resource.SysResourceMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.resource.po.SysResource;
import io.github.jiangbyte.light.system.infrastructure.dao.role.RelRoleResourceMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.RelRoleResource;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 资源仓储实现：MyBatis-Plus 落地 + PO↔Entity 转换。
 */
@Repository
@RequiredArgsConstructor
public class ResourceRepository implements IResourceRepository {

    private final SysResourceMapper mapper;
    private final RelRoleResourceMapper roleResourceMapper;

    @Override
    public long save(ResourceEntity resource) {
        SysResource po = BeanUtil.toBean(resource, SysResource.class);
        mapper.insert(po);
        return po.getId();
    }

    @Override
    public ResourceEntity findById(long id) {
        SysResource po = mapper.selectById(id);
        return po == null ? null : BeanUtil.toBean(po, ResourceEntity.class);
    }

    @Override
    public ResourceEntity findByPermCode(String permCode) {
        SysResource po =
                mapper.selectOne(
                        new LambdaQueryWrapper<SysResource>()
                                .eq(SysResource::getPermCode, permCode));
        return po == null ? null : BeanUtil.toBean(po, ResourceEntity.class);
    }

    @Override
    public List<ResourceEntity> findByIds(List<Long> ids) {
        return SafeIn.query(
                ids,
                chunk ->
                        mapper.selectByIds(chunk).stream()
                                .map(po -> BeanUtil.toBean(po, ResourceEntity.class))
                                .toList());
    }

    @Override
    public Set<Long> findDescendantIds(long rootId) {
        Set<Long> result = new HashSet<>();
        List<Long> frontier = List.of(rootId);
        while (!frontier.isEmpty()) {
            List<Long> next = new ArrayList<>();
            SafeIn.query(
                            frontier,
                            chunk ->
                                    mapper.selectList(
                                            new LambdaQueryWrapper<SysResource>()
                                                    .select(SysResource::getId)
                                                    .in(SysResource::getParentId, chunk)))
                    .forEach(
                            row -> {
                                if (result.add(row.getId())) {
                                    next.add(row.getId());
                                }
                            });
            frontier = next;
        }
        return result;
    }

    @Override
    public boolean existsChildrenByParentIds(List<Long> parentIds) {
        return SafeIn.count(
                        parentIds,
                        chunk -> {
                            Long n =
                                    mapper.selectCount(
                                            new LambdaQueryWrapper<SysResource>()
                                                    .in(SysResource::getParentId, chunk));
                            return n == null ? 0L : n;
                        })
                > 0;
    }

    @Override
    public List<ResourceEntity> list(
            Long parentId, String type, String name, Integer status) {
        LambdaQueryWrapper<SysResource> wrapper =
                new LambdaQueryWrapper<SysResource>()
                        .eq(parentId != null, SysResource::getParentId, parentId)
                        .eq(StrUtil.isNotBlank(type), SysResource::getType, type)
                        .like(StrUtil.isNotBlank(name), SysResource::getName, name)
                        .eq(status != null, SysResource::getStatus, status)
                        .orderByAsc(SysResource::getSort)
                        .orderByAsc(SysResource::getId);
        return mapper.selectList(wrapper).stream().map(po -> BeanUtil.toBean(po, ResourceEntity.class)).toList();
    }

    @Override
    public Page<ResourceEntity> page(
            Page<?> page, String name, String type, Long parentId, Integer status) {
        LambdaQueryWrapper<SysResource> wrapper =
                new LambdaQueryWrapper<SysResource>()
                        .like(StrUtil.isNotBlank(name), SysResource::getName, name)
                        .eq(StrUtil.isNotBlank(type), SysResource::getType, type)
                        .eq(parentId != null, SysResource::getParentId, parentId)
                        .eq(status != null, SysResource::getStatus, status)
                        .orderByAsc(SysResource::getSort)
                        .orderByAsc(SysResource::getId);
        Page<SysResource> result =
                mapper.selectPage(new Page<>(page.getCurrent(), page.getSize()), wrapper);
        Page target = BeanUtil.toBean(result, Page.class);
        target.setRecords(result.getRecords().stream().map(po -> BeanUtil.toBean(po, ResourceEntity.class)).toList());
        return target;
    }

    @Override
    public List<ResourceEntity> findTree(String name, String type, Integer status) {
        LambdaQueryWrapper<SysResource> wrapper =
                new LambdaQueryWrapper<SysResource>()
                        .like(StrUtil.isNotBlank(name), SysResource::getName, name)
                        .eq(StrUtil.isNotBlank(type), SysResource::getType, type)
                        .eq(status != null, SysResource::getStatus, status)
                        .orderByAsc(SysResource::getSort)
                        .orderByAsc(SysResource::getId);
        if (StrUtil.isBlank(type)) {
            SafeIn.apply(wrapper, SysResource::getType, ResourceType.codes());
        }
        return mapper.selectList(wrapper).stream().map(po -> BeanUtil.toBean(po, ResourceEntity.class)).toList();
    }

    @Override
    public void updateById(ResourceEntity patch) {
        mapper.updateById(BeanUtil.toBean(patch, SysResource.class));
    }

    @Override
    public void deleteByIds(List<Long> ids) {
        SafeIn.forEach(ids, mapper::deleteByIds);
    }

    @Override
    public void deleteRoleBindingsByResourceIds(List<Long> ids) {
        SafeIn.forEach(
                ids,
                chunk ->
                        roleResourceMapper.delete(
                                new LambdaQueryWrapper<RelRoleResource>()
                                        .in(RelRoleResource::getResourceId, chunk)));
    }
}
