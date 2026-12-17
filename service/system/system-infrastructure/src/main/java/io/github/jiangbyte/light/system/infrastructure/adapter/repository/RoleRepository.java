package io.github.jiangbyte.light.system.infrastructure.adapter.repository;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
import io.github.jiangbyte.light.types.page.PageResult;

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

    private static final int CHUNK = 500;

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
        List<RoleEntity> result = new ArrayList<>();
        for (int i = 0; i < ids.size(); i += CHUNK) {
            roleMapper
                    .selectByIds(ids.subList(i, Math.min(i + CHUNK, ids.size())))
                    .forEach(po -> result.add(BeanUtil.toBean(po, RoleEntity.class)));
        }
        return result;
    }

    @Override
    public RoleEntity findByCode(String code) {
        SysRole po =
                roleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getCode, code));
        return po == null ? null : BeanUtil.toBean(po, RoleEntity.class);
    }

    @Override
    public PageResult<RoleEntity> page(
            long page, long pageSize, String name, String code, Integer status) {
        LambdaQueryWrapper<SysRole> wrapper =
                new LambdaQueryWrapper<SysRole>()
                        .like(StrUtil.isNotBlank(name), SysRole::getName, name)
                        .eq(StrUtil.isNotBlank(code), SysRole::getCode, code)
                        .eq(status != null, SysRole::getStatus, status)
                        .orderByDesc(SysRole::getId);
        Page<SysRole> result = roleMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(po -> BeanUtil.toBean(po, RoleEntity.class)).toList(),
                page,
                pageSize,
                result.getTotal());
    }

    @Override
    public void updateById(RoleEntity patch) {
        roleMapper.updateById(BeanUtil.toBean(patch, SysRole.class));
    }

    @Override
    public void deleteByIds(List<Long> ids) {
        for (int i = 0; i < ids.size(); i += CHUNK) {
            roleMapper.deleteByIds(ids.subList(i, Math.min(i + CHUNK, ids.size())));
        }
    }

    @Override
    public boolean existsUserBinding(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return false;
        }
        Long count =
                userRoleMapper.selectCount(
                        new LambdaQueryWrapper<RelUserRole>().in(RelUserRole::getRoleId, roleIds));
        return count != null && count > 0;
    }

    @Override
    public long countExistingOrgs(List<Long> orgIds) {
        if (orgIds == null || orgIds.isEmpty()) {
            return 0;
        }
        Long count =
                orgMapper.selectCount(
                        new LambdaQueryWrapper<SysOrg>().in(SysOrg::getId, orgIds));
        return count == null ? 0 : count;
    }

    @Override
    public long countExistingResources(List<Long> resourceIds) {
        if (resourceIds == null || resourceIds.isEmpty()) {
            return 0;
        }
        Long count =
                resourceMapper.selectCount(
                        new LambdaQueryWrapper<SysResource>()
                                .in(SysResource::getId, resourceIds));
        return count == null ? 0 : count;
    }

    @Override
    public Map<Long, List<Long>> findOrgIdsByRoleIds(List<Long> roleIds) {
        Map<Long, List<Long>> result = new HashMap<>();
        if (roleIds == null || roleIds.isEmpty()) {
            return result;
        }
        for (int i = 0; i < roleIds.size(); i += CHUNK) {
            List<Long> chunk = roleIds.subList(i, Math.min(i + CHUNK, roleIds.size()));
            roleOrgsMapper
                    .selectList(
                            new LambdaQueryWrapper<RelRoleOrgs>()
                                    .select(RelRoleOrgs::getRoleId, RelRoleOrgs::getOrgId)
                                    .in(RelRoleOrgs::getRoleId, chunk))
                    .forEach(
                            row ->
                                    result
                                            .computeIfAbsent(row.getRoleId(), key -> new ArrayList<>())
                                            .add(row.getOrgId()));
        }
        return result;
    }

    @Override
    public Map<Long, List<Long>> findResourceIdsByRoleIds(List<Long> roleIds) {
        Map<Long, List<Long>> result = new HashMap<>();
        if (roleIds == null || roleIds.isEmpty()) {
            return result;
        }
        for (int i = 0; i < roleIds.size(); i += CHUNK) {
            List<Long> chunk = roleIds.subList(i, Math.min(i + CHUNK, roleIds.size()));
            roleResourceMapper
                    .selectList(
                            new LambdaQueryWrapper<RelRoleResource>()
                                    .select(RelRoleResource::getRoleId, RelRoleResource::getResourceId)
                                    .in(RelRoleResource::getRoleId, chunk))
                    .forEach(
                            row ->
                                    result
                                            .computeIfAbsent(row.getRoleId(), key -> new ArrayList<>())
                                            .add(row.getResourceId()));
        }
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
        for (int i = 0; i < roleIds.size(); i += CHUNK) {
            List<Long> chunk = roleIds.subList(i, Math.min(i + CHUNK, roleIds.size()));
            roleOrgsMapper.delete(
                    new LambdaQueryWrapper<RelRoleOrgs>().in(RelRoleOrgs::getRoleId, chunk));
        }
    }

    @Override
    public void bindResources(long roleId, List<Long> resourceIds, long operator) {
        if (resourceIds == null || resourceIds.isEmpty()) {
            return;
        }
        // 1. 查已绑定对，后续仅插入缺失部分（幂等）
        Set<Long> bound = new HashSet<>();
        for (int i = 0; i < resourceIds.size(); i += CHUNK) {
            List<Long> chunk = resourceIds.subList(i, Math.min(i + CHUNK, resourceIds.size()));
            roleResourceMapper
                    .selectList(
                            new LambdaQueryWrapper<RelRoleResource>()
                                    .select(RelRoleResource::getResourceId)
                                    .eq(RelRoleResource::getRoleId, roleId)
                                    .in(RelRoleResource::getResourceId, chunk))
                    .forEach(row -> bound.add(row.getResourceId()));
        }
        // 2. 取资源类型快照
        Map<Long, String> typeById = new LinkedHashMap<>();
        for (int i = 0; i < resourceIds.size(); i += CHUNK) {
            List<Long> chunk = resourceIds.subList(i, Math.min(i + CHUNK, resourceIds.size()));
            resourceMapper
                    .selectByIds(chunk)
                    .forEach(row -> typeById.put(row.getId(), row.getType()));
        }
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
        for (int i = 0; i < resourceIds.size(); i += CHUNK) {
            List<Long> chunk = resourceIds.subList(i, Math.min(i + CHUNK, resourceIds.size()));
            roleResourceMapper.delete(
                    new LambdaQueryWrapper<RelRoleResource>()
                            .eq(RelRoleResource::getRoleId, roleId)
                            .in(RelRoleResource::getResourceId, chunk));
        }
    }

    @Override
    public void deleteResourceBindingsByRoleIds(List<Long> roleIds) {
        for (int i = 0; i < roleIds.size(); i += CHUNK) {
            List<Long> chunk = roleIds.subList(i, Math.min(i + CHUNK, roleIds.size()));
            roleResourceMapper.delete(
                    new LambdaQueryWrapper<RelRoleResource>()
                            .in(RelRoleResource::getRoleId, chunk));
        }
    }
}
