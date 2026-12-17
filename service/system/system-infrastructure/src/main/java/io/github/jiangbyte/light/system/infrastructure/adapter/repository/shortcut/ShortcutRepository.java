package io.github.jiangbyte.light.system.infrastructure.adapter.repository.shortcut;

import cn.hutool.core.bean.BeanUtil;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.system.domain.shortcut.adapter.repository.IShortcutRepository;
import io.github.jiangbyte.light.system.domain.shortcut.model.entity.ShortcutEntity;
import io.github.jiangbyte.light.system.domain.shortcut.model.valobj.ResourceNodeResult;
import io.github.jiangbyte.light.system.infrastructure.dao.resource.SysResourceMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.resource.po.SysResource;
import io.github.jiangbyte.light.system.infrastructure.dao.role.RelRoleResourceMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.role.SysRoleMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.RelRoleResource;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.SysRole;
import io.github.jiangbyte.light.system.infrastructure.dao.shortcut.SysShortcutMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.shortcut.po.SysShortcut;
import io.github.jiangbyte.light.system.infrastructure.dao.user.RelUserRoleMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.RelUserRole;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 快捷入口仓储实现：MyBatis-Plus 落地 + 跨资源/角色/用户表查询全部收敛于此。
 */
@Repository
@RequiredArgsConstructor
public class ShortcutRepository implements IShortcutRepository {

    private static final int CHUNK = 500;

    private final SysShortcutMapper shortcutMapper;
    private final SysResourceMapper resourceMapper;
    private final RelUserRoleMapper userRoleMapper;
    private final RelRoleResourceMapper roleResourceMapper;
    private final SysRoleMapper roleMapper;

    @Override
    public long save(ShortcutEntity shortcut) {
        SysShortcut po = BeanUtil.toBean(shortcut, SysShortcut.class);
        shortcutMapper.insert(po);
        return po.getId();
    }

    @Override
    public ShortcutEntity findById(long id) {
        SysShortcut po = shortcutMapper.selectById(id);
        return po == null ? null : BeanUtil.toBean(po, ShortcutEntity.class);
    }

    @Override
    public void updateById(ShortcutEntity patch) {
        shortcutMapper.updateById(BeanUtil.toBean(patch, SysShortcut.class));
    }

    @Override
    public List<ShortcutEntity> listByUser(long userId, int limit) {
        return shortcutMapper
                .selectPage(
                        new Page<>(1, limit, false),
                        new LambdaQueryWrapper<SysShortcut>()
                                .eq(SysShortcut::getUserId, userId)
                                .orderByAsc(SysShortcut::getSort)
                                .orderByAsc(SysShortcut::getCreatedAt))
                .getRecords()
                .stream()
                .map(po -> BeanUtil.toBean(po, ShortcutEntity.class))
                .toList();
    }

    @Override
    public long countByUser(long userId) {
        Long count =
                shortcutMapper.selectCount(
                        new LambdaQueryWrapper<SysShortcut>().eq(SysShortcut::getUserId, userId));
        return count == null ? 0L : count;
    }

    @Override
    public long countByUserAndResource(long userId, long resourceId) {
        Long count =
                shortcutMapper.selectCount(
                        new LambdaQueryWrapper<SysShortcut>()
                                .eq(SysShortcut::getUserId, userId)
                                .eq(SysShortcut::getResourceId, resourceId));
        return count == null ? 0L : count;
    }

    @Override
    public void deleteByIdsAndUser(List<Long> ids, long userId) {
        for (int i = 0; i < ids.size(); i += CHUNK) {
            List<Long> chunk = ids.subList(i, Math.min(i + CHUNK, ids.size()));
            shortcutMapper.delete(
                    new LambdaQueryWrapper<SysShortcut>()
                            .eq(SysShortcut::getUserId, userId)
                            .in(SysShortcut::getId, chunk));
        }
    }

    @Override
    public ResourceNodeResult findResourceById(long id) {
        SysResource po = resourceMapper.selectById(id);
        return po == null ? null : BeanUtil.toBean(po, ResourceNodeResult.class);
    }

    @Override
    public Map<Long, ResourceNodeResult> loadResourceClosure(List<Long> seedIds) {
        Map<Long, ResourceNodeResult> resMap = new HashMap<>();
        List<Long> pending = new ArrayList<>(new LinkedHashSet<>(seedIds));
        while (!pending.isEmpty()) {
            List<Long> next = new ArrayList<>();
            for (int i = 0; i < pending.size(); i += CHUNK) {
                List<Long> chunk = pending.subList(i, Math.min(i + CHUNK, pending.size()));
                for (SysResource row : resourceMapper.selectByIds(chunk)) {
                    ResourceNodeResult node = BeanUtil.toBean(row, ResourceNodeResult.class);
                    if (resMap.putIfAbsent(node.getId(), node) == null
                            && node.getParentId() != null
                            && node.getParentId() > 0
                            && !resMap.containsKey(node.getParentId())) {
                        next.add(node.getParentId());
                    }
                }
            }
            pending = new ArrayList<>(new LinkedHashSet<>(next));
        }
        return resMap;
    }

    @Override
    public Set<Long> ownedResourceIds(long userId) {
        List<Long> roleIds =
                userRoleMapper
                        .selectList(
                                new LambdaQueryWrapper<RelUserRole>()
                                        .select(RelUserRole::getRoleId)
                                        .eq(RelUserRole::getUserId, userId))
                        .stream()
                        .map(RelUserRole::getRoleId)
                        .distinct()
                        .toList();
        if (roleIds.isEmpty()) {
            return Set.of();
        }
        List<Long> enabled = new ArrayList<>();
        for (int i = 0; i < roleIds.size(); i += CHUNK) {
            List<Long> chunk = roleIds.subList(i, Math.min(i + CHUNK, roleIds.size()));
            roleMapper
                    .selectList(
                            new LambdaQueryWrapper<SysRole>()
                                    .select(SysRole::getId)
                                    .in(SysRole::getId, chunk)
                                    .eq(SysRole::getStatus, 1))
                    .forEach(r -> enabled.add(r.getId()));
        }
        if (enabled.isEmpty()) {
            return Set.of();
        }
        Set<Long> resourceIds = new HashSet<>();
        for (int i = 0; i < enabled.size(); i += CHUNK) {
            List<Long> chunk = enabled.subList(i, Math.min(i + CHUNK, enabled.size()));
            roleResourceMapper
                    .selectList(
                            new LambdaQueryWrapper<RelRoleResource>()
                                    .select(RelRoleResource::getResourceId)
                                    .in(RelRoleResource::getRoleId, chunk))
                    .forEach(r -> resourceIds.add(r.getResourceId()));
        }
        return resourceIds;
    }
}
