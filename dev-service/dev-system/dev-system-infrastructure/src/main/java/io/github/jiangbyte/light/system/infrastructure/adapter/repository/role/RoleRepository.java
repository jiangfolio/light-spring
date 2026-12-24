package io.github.jiangbyte.light.system.infrastructure.adapter.repository.role;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.util.SafeIn;
import io.github.jiangbyte.light.system.domain.role.adapter.repository.IRoleRepository;
import io.github.jiangbyte.light.system.domain.role.model.entity.RoleEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.org.SysOrgMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.org.po.SysOrg;
import io.github.jiangbyte.light.system.infrastructure.dao.resource.SysResourceMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.resource.po.SysResource;
import io.github.jiangbyte.light.system.infrastructure.dao.role.RelRoleOrgsMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.role.RelRoleResourceMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.role.SysRoleMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.RelRoleOrgs;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.RelRoleResource;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.SysRole;
import io.github.jiangbyte.light.system.infrastructure.dao.user.RelUserRoleMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.RelUserRole;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 角色仓储实现：MyBatis-Plus 落地 + PO↔Entity 转换。
 */
@Repository
@RequiredArgsConstructor
public class RoleRepository implements IRoleRepository {

    private final SysRoleMapper roleMapper;
    private final RelRoleResourceMapper roleResourceMapper;
    private final RelRoleOrgsMapper roleOrgsMapper;
    private final RelUserRoleMapper userRoleMapper;
    private final SysOrgMapper orgMapper;
    private final SysResourceMapper resourceMapper;

    @Override
    public long save(RoleEntity role) {
        SysRole po = BeanUtil.toBean(role, SysRole.class);
        roleMapper.insert(po);
        return po.getId();
    }

    @Override
    public RoleEntity findById(long id) {
        SysRole po = roleMapper.selectById(id);
        return po == null ? null : BeanUtil.toBean(po, RoleEntity.class);
    }

    @Override
    public List<RoleEntity> findByIds(List<Long> ids) {
        return SafeIn.query(
                ids,
                chunk ->
                        roleMapper.selectByIds(chunk).stream()
                                .map(po -> BeanUtil.toBean(po, RoleEntity.class))
                                .toList());
    }

    @Override
    public RoleEntity findByCode(String code) {
        SysRole po =
                roleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getCode, code));
        return po == null ? null : BeanUtil.toBean(po, RoleEntity.class);
    }

    @Override
    public Page<RoleEntity> page(Page<?> page, String name, String code, Integer status) {
        LambdaQueryWrapper<SysRole> wrapper =
                new LambdaQueryWrapper<SysRole>()
                        .like(StrUtil.isNotBlank(name), SysRole::getName, name)
                        .eq(StrUtil.isNotBlank(code), SysRole::getCode, code)
                        .eq(status != null, SysRole::getStatus, status)
                        .orderByDesc(SysRole::getId);
        Page<SysRole> result =
                roleMapper.selectPage(new Page<>(page.getCurrent(), page.getSize()), wrapper);
        Page target = BeanUtil.toBean(result, Page.class);
        target.setRecords(result.getRecords().stream().map(po -> BeanUtil.toBean(po, RoleEntity.class)).toList());
        return target;
    }

    @Override
    public void updateById(RoleEntity patch) {
        roleMapper.updateById(BeanUtil.toBean(patch, SysRole.class));
    }

    @Override
    public void deleteByIds(List<Long> ids) {
        SafeIn.forEach(ids, roleMapper::deleteByIds);
    }

    @Override
    public boolean existsUserBinding(List<Long> roleIds) {
        return SafeIn.count(
                        roleIds,
                        chunk -> {
                            Long n =
                                    userRoleMapper.selectCount(
                                            new LambdaQueryWrapper<RelUserRole>()
                                                    .in(RelUserRole::getRoleId, chunk));
                            return n == null ? 0L : n;
                        })
                > 0;
    }

    @Override
    public long countExistingOrgs(List<Long> orgIds) {
        return SafeIn.count(
                orgIds,
                chunk -> {
                    Long n =
                            orgMapper.selectCount(
                                    new LambdaQueryWrapper<SysOrg>().in(SysOrg::getId, chunk));
                    return n == null ? 0L : n;
                });
    }

    @Override
    public long countExistingResources(List<Long> resourceIds) {
        return SafeIn.count(
                resourceIds,
                chunk -> {
                    Long n =
                            resourceMapper.selectCount(
                                    new LambdaQueryWrapper<SysResource>()
                                            .in(SysResource::getId, chunk));
                    return n == null ? 0L : n;
                });
    }

    @Override
    public Map<Long, List<Long>> findOrgIdsByRoleIds(List<Long> roleIds) {
        Map<Long, List<Long>> result = new HashMap<>();
        SafeIn.query(
                        roleIds,
                        chunk ->
                                roleOrgsMapper.selectList(
                                        new LambdaQueryWrapper<RelRoleOrgs>()
                                                .select(RelRoleOrgs::getRoleId, RelRoleOrgs::getOrgId)
                                                .in(RelRoleOrgs::getRoleId, chunk)))
                .forEach(
                        row ->
                                result
                                        .computeIfAbsent(row.getRoleId(), key -> new ArrayList<>())
                                        .add(row.getOrgId()));
        return result;
    }

    @Override
    public Map<Long, List<Long>> findResourceIdsByRoleIds(List<Long> roleIds) {
        Map<Long, List<Long>> result = new HashMap<>();
        SafeIn.query(
                        roleIds,
                        chunk ->
                                roleResourceMapper.selectList(
                                        new LambdaQueryWrapper<RelRoleResource>()
                                                .select(
                                                        RelRoleResource::getRoleId,
                                                        RelRoleResource::getResourceId)
                                                .in(RelRoleResource::getRoleId, chunk)))
                .forEach(
                        row ->
                                result
                                        .computeIfAbsent(row.getRoleId(), key -> new ArrayList<>())
                                        .add(row.getResourceId()));
        return result;
    }

    @Override
    public void replaceOrgBindings(long roleId, List<Long> orgIds, long operator) {
        clearOrgBindings(roleId);
        if (orgIds == null || orgIds.isEmpty()) {
            return;
        }
        for (Long orgId : orgIds) {
            RelRoleOrgs rel = new RelRoleOrgs();
            rel.setRoleId(roleId);
            rel.setOrgId(orgId);
            rel.setCreatedBy(operator);
            roleOrgsMapper.insert(rel);
        }
    }

    @Override
    public void clearOrgBindings(long roleId) {
        roleOrgsMapper.delete(
                new LambdaQueryWrapper<RelRoleOrgs>().eq(RelRoleOrgs::getRoleId, roleId));
    }

    @Override
    public void deleteOrgBindingsByRoleIds(List<Long> roleIds) {
        SafeIn.forEach(
                roleIds,
                chunk ->
                        roleOrgsMapper.delete(
                                new LambdaQueryWrapper<RelRoleOrgs>().in(RelRoleOrgs::getRoleId, chunk)));
    }

    @Override
    public void bindResources(long roleId, List<Long> resourceIds, long operator) {
        if (resourceIds == null || resourceIds.isEmpty()) {
            return;
        }
        // 1. 查已绑定对，后续仅插入缺失部分（幂等）
        Set<Long> bound = new HashSet<>();
        SafeIn.query(
                        resourceIds,
                        chunk ->
                                roleResourceMapper.selectList(
                                        new LambdaQueryWrapper<RelRoleResource>()
                                                .select(RelRoleResource::getResourceId)
                                                .eq(RelRoleResource::getRoleId, roleId)
                                                .in(RelRoleResource::getResourceId, chunk)))
                .forEach(row -> bound.add(row.getResourceId()));
        // 2. 取资源类型快照
        Map<Long, String> typeById = new LinkedHashMap<>();
        SafeIn.query(resourceIds, resourceMapper::selectByIds)
                .forEach(row -> typeById.put(row.getId(), row.getType()));
        // 3. 插入缺失的绑定对
        for (Long resourceId : resourceIds) {
            if (bound.contains(resourceId)) {
                continue;
            }
            RelRoleResource rel = new RelRoleResource();
            rel.setRoleId(roleId);
            rel.setResourceId(resourceId);
            rel.setResourceType(StrUtil.blankToDefault(typeById.get(resourceId), ""));
            rel.setCreatedBy(operator);
            roleResourceMapper.insert(rel);
        }
    }

    @Override
    public void unbindResources(long roleId, List<Long> resourceIds) {
        if (resourceIds == null || resourceIds.isEmpty()) {
            return;
        }
        SafeIn.forEach(
                resourceIds,
                chunk ->
                        roleResourceMapper.delete(
                                new LambdaQueryWrapper<RelRoleResource>()
                                        .eq(RelRoleResource::getRoleId, roleId)
                                        .in(RelRoleResource::getResourceId, chunk)));
    }

    @Override
    public void deleteResourceBindingsByRoleIds(List<Long> roleIds) {
        SafeIn.forEach(
                roleIds,
                chunk ->
                        roleResourceMapper.delete(
                                new LambdaQueryWrapper<RelRoleResource>()
                                        .in(RelRoleResource::getRoleId, chunk)));
    }
}
