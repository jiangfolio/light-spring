package io.github.jiangbyte.light.system.infrastructure.adapter.repository.user;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.system.domain.user.adapter.repository.IUserRepository;
import io.github.jiangbyte.light.system.domain.user.model.entity.PasswordHistoryEntity;
import io.github.jiangbyte.light.system.domain.user.model.entity.ResourceEntity;
import io.github.jiangbyte.light.system.domain.user.model.entity.RoleEntity;
import io.github.jiangbyte.light.system.domain.user.model.entity.UserEntity;
import io.github.jiangbyte.light.system.domain.user.model.entity.UserFileMeta;
import io.github.jiangbyte.light.system.domain.user.model.entity.UserRoleRelEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.file.SysFileMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.file.po.SysFile;
import io.github.jiangbyte.light.system.infrastructure.dao.org.SysOrgMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.resource.SysResourceMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.resource.po.SysResource;
import io.github.jiangbyte.light.system.infrastructure.dao.role.RelRoleResourceMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.role.SysRoleMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.RelRoleResource;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.SysRole;
import io.github.jiangbyte.light.system.infrastructure.dao.user.RelUserRoleMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.user.SysPasswordHistoryMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.user.SysUserMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.RelUserRole;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.SysPasswordHistory;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.SysUser;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 系统用户仓储实现：MyBatis-Plus 落地 + PO↔Entity 转换。
 *
 * <p>用户上下文需要读取角色/资源/组织数据，因此在此适配器内注入对应上下文 Mapper，领域侧只看到领域实体。
 */
@Repository
@RequiredArgsConstructor
public class UserRepository implements IUserRepository {

    private static final int CHUNK = 500;

    private final SysUserMapper userMapper;
    private final RelUserRoleMapper userRoleMapper;
    private final SysPasswordHistoryMapper historyMapper;
    private final SysRoleMapper roleMapper;
    private final RelRoleResourceMapper roleResourceMapper;
    private final SysResourceMapper resourceMapper;
    private final SysOrgMapper orgMapper;
    private final SysFileMapper fileMapper;


    @Override
    public long save(UserEntity user) {
        SysUser po = BeanUtil.toBean(user, SysUser.class);
        userMapper.insert(po);
        return po.getId();
    }

    @Override
    public UserEntity findById(long id) {
        SysUser po = userMapper.selectById(id);
        return po == null ? null : BeanUtil.toBean(po, UserEntity.class);
    }

    @Override
    public UserEntity findByUsername(String username) {
        SysUser po =
                userMapper.selectOne(
                        new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
        return po == null ? null : BeanUtil.toBean(po, UserEntity.class);
    }

    @Override
    public List<UserEntity> findByIds(List<Long> ids) {
        List<UserEntity> result = new ArrayList<>();
        for (int i = 0; i < ids.size(); i += CHUNK) {
            List<Long> chunk = ids.subList(i, Math.min(i + CHUNK, ids.size()));
            userMapper.selectByIds(chunk).forEach(po -> result.add(BeanUtil.toBean(po, UserEntity.class)));
        }
        return result;
    }

    @Override
    public Page<UserEntity> page(
            Page<?> requestedPage,
            String username,
            Long orgId,
            Integer status,
            Long onlyUserId,
            Collection<Long> visibleOrgIds) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (onlyUserId != null) {
            wrapper.eq(SysUser::getId, onlyUserId);
        }
        if (visibleOrgIds != null) {
            if (visibleOrgIds.isEmpty()) {
                return new Page<UserEntity>(requestedPage.getCurrent(), requestedPage.getSize(), 0);
            }
            wrapper.in(SysUser::getOrgId, visibleOrgIds);
        }
        wrapper.like(StrUtil.isNotBlank(username), SysUser::getUsername, username)
                .eq(orgId != null, SysUser::getOrgId, orgId)
                .eq(status != null, SysUser::getStatus, status)
                .orderByDesc(SysUser::getCreatedAt);
        Page<SysUser> result =
                userMapper.selectPage(
                        new Page<>(requestedPage.getCurrent(), requestedPage.getSize()), wrapper);
        Page target = BeanUtil.toBean(result, Page.class);
        target.setRecords(result.getRecords().stream().map(po -> BeanUtil.toBean(po, UserEntity.class)).toList());
        return target;
    }

    @Override
    public void deleteByIds(List<Long> ids) {
        for (int i = 0; i < ids.size(); i += CHUNK) {
            userMapper.deleteByIds(ids.subList(i, Math.min(i + CHUNK, ids.size())));
        }
    }

    @Override
    public void updateProfile(
            long id, Long orgId, String nickname, Integer status, long operator) {
        LambdaUpdateWrapper<SysUser> update =
                new LambdaUpdateWrapper<SysUser>()
                        .eq(SysUser::getId, id)
                        .set(SysUser::getUpdatedBy, operator);
        if (orgId != null) {
            update.set(SysUser::getOrgId, orgId);
        }
        if (nickname != null) {
            update.set(SysUser::getNickname, nickname);
        }
        if (status != null) {
            update.set(SysUser::getStatus, status);
            // 启用时清失败计数与锁定；停用时递增认证代际吊销旧 token
            if (status == 1) {
                update.set(SysUser::getFailCount, 0).set(SysUser::getLockedUntil, null);
            } else {
                SysUser current = userMapper.selectById(id);
                if (current != null) {
                    update.set(
                            SysUser::getAuthVersion, nextAuthVersion(current.getAuthVersion()));
                }
            }
        }
        userMapper.update(null, update);
    }

    @Override
    public void updatePassword(long id, String passwordHash, long operator) {
        // 1. 读当前认证代际，ORM 写入 next（禁止 setSql 自增）
        SysUser current = userMapper.selectById(id);
        if (current == null) {
            return;
        }
        // 2. 改密并递增代际、强制下次改密、清空锁定
        userMapper.update(
                null,
                new LambdaUpdateWrapper<SysUser>()
                        .eq(SysUser::getId, id)
                        .set(SysUser::getAuthVersion, nextAuthVersion(current.getAuthVersion()))
                        .set(SysUser::getPasswordHash, passwordHash)
                        .set(SysUser::getPasswordChangedAt, LocalDateTime.now())
                        .set(SysUser::getMustChangePassword, 1)
                        .set(SysUser::getFailCount, 0)
                        .set(SysUser::getLockedUntil, null)
                        .set(SysUser::getUpdatedBy, operator));
    }

    @Override
    public void unlock(long id, long operator) {
        userMapper.update(
                null,
                new LambdaUpdateWrapper<SysUser>()
                        .eq(SysUser::getId, id)
                        .set(SysUser::getFailCount, 0)
                        .set(SysUser::getLockedUntil, null)
                        .set(SysUser::getUpdatedBy, operator));
    }

    @Override
    public void updateAvatar(long id, String avatar, long operator) {
        SysUser patch = new SysUser();
        patch.setId(id);
        patch.setAvatar(avatar);
        patch.setUpdatedBy(operator);
        userMapper.updateById(patch);
    }

    @Override
    public void deletePasswordHistoryByUserIds(List<Long> userIds) {
        for (int i = 0; i < userIds.size(); i += CHUNK) {
            List<Long> chunk = userIds.subList(i, Math.min(i + CHUNK, userIds.size()));
            historyMapper.delete(
                    new LambdaQueryWrapper<SysPasswordHistory>()
                            .in(SysPasswordHistory::getUserId, chunk));
        }
    }

    @Override
    public List<String> recentPasswordHashes(long userId, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return historyMapper
                .selectPage(
                        new Page<>(1, limit, false),
                        new LambdaQueryWrapper<SysPasswordHistory>()
                                .select(SysPasswordHistory::getPasswordHash)
                                .eq(SysPasswordHistory::getUserId, userId)
                                .orderByDesc(SysPasswordHistory::getId))
                .getRecords()
                .stream()
                .map(SysPasswordHistory::getPasswordHash)
                .toList();
    }

    @Override
    public void savePasswordHistory(long userId, String passwordHash) {
        PasswordHistoryEntity history = new PasswordHistoryEntity();
        history.setUserId(userId);
        history.setPasswordHash(passwordHash);
        historyMapper.insert(BeanUtil.toBean(history, SysPasswordHistory.class));
    }

    @Override
    public void trimPasswordHistory(long userId, int keep) {
        if (keep <= 0) {
            return;
        }
        List<SysPasswordHistory> newest =
                historyMapper
                        .selectPage(
                                new Page<>(1, keep, false),
                                new LambdaQueryWrapper<SysPasswordHistory>()
                                        .select(SysPasswordHistory::getId)
                                        .eq(SysPasswordHistory::getUserId, userId)
                                        .orderByDesc(SysPasswordHistory::getId))
                        .getRecords();
        if (newest.isEmpty()) {
            return;
        }
        List<Long> keepIds = newest.stream().map(SysPasswordHistory::getId).toList();
        historyMapper.delete(
                new LambdaQueryWrapper<SysPasswordHistory>()
                        .eq(SysPasswordHistory::getUserId, userId)
                        .notIn(SysPasswordHistory::getId, keepIds));
    }

    @Override
    public List<UserRoleRelEntity> findUserRolesByUserIds(List<Long> userIds) {
        List<UserRoleRelEntity> result = new ArrayList<>();
        if (userIds == null || userIds.isEmpty()) {
            return result;
        }
        for (int i = 0; i < userIds.size(); i += CHUNK) {
            List<Long> chunk = userIds.subList(i, Math.min(i + CHUNK, userIds.size()));
            userRoleMapper
                    .selectList(
                            new LambdaQueryWrapper<RelUserRole>()
                                    .select(RelUserRole::getUserId, RelUserRole::getRoleId)
                                    .in(RelUserRole::getUserId, chunk))
                    .forEach(po -> result.add(BeanUtil.toBean(po, UserRoleRelEntity.class)));
        }
        return result;
    }

    @Override
    public List<Long> findRoleIdsByUserId(long userId) {
        return userRoleMapper
                .selectList(
                        new LambdaQueryWrapper<RelUserRole>()
                                .select(RelUserRole::getRoleId)
                                .eq(RelUserRole::getUserId, userId))
                .stream()
                .map(RelUserRole::getRoleId)
                .distinct()
                .toList();
    }

    @Override
    public Set<Long> findBoundRoleIds(long userId, Collection<Long> roleIds) {
        Set<Long> result = new LinkedHashSet<>();
        if (roleIds == null || roleIds.isEmpty()) {
            return result;
        }
        userRoleMapper
                .selectList(
                        new LambdaQueryWrapper<RelUserRole>()
                                .select(RelUserRole::getRoleId)
                                .eq(RelUserRole::getUserId, userId)
                                .in(RelUserRole::getRoleId, roleIds))
                .forEach(po -> result.add(po.getRoleId()));
        return result;
    }

    @Override
    public void saveUserRole(long userId, long roleId, long operator) {
        UserRoleRelEntity rel = new UserRoleRelEntity();
        rel.setUserId(userId);
        rel.setRoleId(roleId);
        rel.setCreatedBy(operator);
        userRoleMapper.insert(BeanUtil.toBean(rel, RelUserRole.class));
    }

    @Override
    public void deleteUserRoles(long userId, Collection<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        List<Long> ids = new ArrayList<>(roleIds);
        for (int i = 0; i < ids.size(); i += CHUNK) {
            userRoleMapper.delete(
                    new LambdaQueryWrapper<RelUserRole>()
                            .eq(RelUserRole::getUserId, userId)
                            .in(RelUserRole::getRoleId, ids.subList(i, Math.min(i + CHUNK, ids.size()))));
        }
    }

    @Override
    public void deleteUserRolesByUserIds(List<Long> userIds) {
        for (int i = 0; i < userIds.size(); i += CHUNK) {
            List<Long> chunk = userIds.subList(i, Math.min(i + CHUNK, userIds.size()));
            userRoleMapper.delete(
                    new LambdaQueryWrapper<RelUserRole>().in(RelUserRole::getUserId, chunk));
        }
    }

    @Override
    public List<RoleEntity> findRolesByIds(List<Long> roleIds) {
        List<RoleEntity> result = new ArrayList<>();
        for (int i = 0; i < roleIds.size(); i += CHUNK) {
            List<Long> chunk = roleIds.subList(i, Math.min(i + CHUNK, roleIds.size()));
            roleMapper.selectByIds(chunk).forEach(po -> result.add(BeanUtil.toBean(po, RoleEntity.class)));
        }
        return result;
    }

    @Override
    public List<Long> findEnabledRoleIds(Collection<Long> roleIds) {
        List<Long> result = new ArrayList<>();
        if (roleIds == null || roleIds.isEmpty()) {
            return result;
        }
        List<Long> ids = new ArrayList<>(roleIds);
        for (int i = 0; i < ids.size(); i += CHUNK) {
            List<Long> chunk = ids.subList(i, Math.min(i + CHUNK, ids.size()));
            roleMapper
                    .selectList(
                            new LambdaQueryWrapper<SysRole>()
                                    .select(SysRole::getId)
                                    .in(SysRole::getId, chunk)
                                    .eq(SysRole::getStatus, 1))
                    .forEach(po -> result.add(po.getId()));
        }
        return result;
    }

    @Override
    public boolean orgExists(long orgId) {
        return orgMapper.selectById(orgId) != null;
    }

    @Override
    public long findUserOrgId(long userId) {
        SysUser user = userMapper.selectById(userId);
        return user == null || user.getOrgId() == null ? 0 : user.getOrgId();
    }

    @Override
    public Set<Long> findResourceIdsByRoleIds(Collection<Long> roleIds) {
        Set<Long> result = new LinkedHashSet<>();
        if (roleIds == null || roleIds.isEmpty()) {
            return result;
        }
        List<Long> ids = new ArrayList<>(roleIds);
        for (int i = 0; i < ids.size(); i += CHUNK) {
            List<Long> chunk = ids.subList(i, Math.min(i + CHUNK, ids.size()));
            roleResourceMapper
                    .selectList(
                            new LambdaQueryWrapper<RelRoleResource>()
                                    .select(RelRoleResource::getResourceId)
                                    .in(RelRoleResource::getRoleId, chunk))
                    .forEach(po -> result.add(po.getResourceId()));
        }
        return result;
    }

    @Override
    public List<ResourceEntity> findEnabledResourcesByIds(Collection<Long> sourceIds) {
        List<ResourceEntity> result = new ArrayList<>();
        if (sourceIds == null || sourceIds.isEmpty()) {
            return result;
        }
        List<Long> ids = new ArrayList<>(sourceIds);
        for (int i = 0; i < ids.size(); i += CHUNK) {
            List<Long> chunk = ids.subList(i, Math.min(i + CHUNK, ids.size()));
            resourceMapper
                    .selectList(
                            new LambdaQueryWrapper<SysResource>()
                                    .in(SysResource::getId, chunk)
                                    .eq(SysResource::getStatus, 1)
                                    .orderByAsc(SysResource::getSort)
                                    .orderByAsc(SysResource::getId))
                    .forEach(po -> result.add(BeanUtil.toBean(po, ResourceEntity.class)));
        }
        return result;
    }

    @Override
    public List<ResourceEntity> findEnabledResourcesWithAncestors(Collection<Long> ids) {
        // 1. 先取绑定资源（启用），保持查询顺序
        Map<Long, ResourceEntity> resources = new LinkedHashMap<>();
        for (ResourceEntity row : findEnabledResourcesByIds(ids)) {
            resources.put(row.getId(), row);
        }
        if (resources.isEmpty()) {
            return List.of();
        }
        // 2. BFS 补齐启用祖先，避免孤儿抬根破坏菜单树
        Set<Long> visited = new HashSet<>(resources.keySet());
        List<Long> pending =
                resources.values().stream()
                        .map(ResourceEntity::getParentId)
                        .filter(p -> p != null && p > 0 && !visited.contains(p))
                        .distinct()
                        .toList();
        while (!pending.isEmpty()) {
            List<Long> next = new ArrayList<>();
            for (int i = 0; i < pending.size(); i += CHUNK) {
                List<Long> chunk = pending.subList(i, Math.min(i + CHUNK, pending.size()));
                resourceMapper
                        .selectList(
                                new LambdaQueryWrapper<SysResource>()
                                        .in(SysResource::getId, chunk)
                                        .eq(SysResource::getStatus, 1))
                        .forEach(
                                po -> {
                                    if (resources.putIfAbsent(
                                                    po.getId(), BeanUtil.toBean(po, ResourceEntity.class))
                                            == null) {
                                        visited.add(po.getId());
                                        if (po.getParentId() != null
                                                && po.getParentId() > 0
                                                && !visited.contains(po.getParentId())) {
                                            next.add(po.getParentId());
                                        }
                                    }
                                });
            }
            pending = next.stream().filter(p -> !visited.contains(p)).distinct().toList();
        }
        // 3. 按 sort/id 重排，供上层组装树
        return resources.values().stream()
                .sorted(
                        Comparator.comparing(
                                        (ResourceEntity r) -> r.getSort() == null ? 0 : r.getSort())
                                .thenComparing(r -> r.getId() == null ? 0L : r.getId()))
                .toList();
    }

    @Override
    public UserFileMeta findFileMetaByKey(String objectKey) {
        SysFile po =
                fileMapper.selectOne(
                        new LambdaQueryWrapper<SysFile>().eq(SysFile::getObjectKey, objectKey));
        if (po == null) {
            return null;
        }
        UserFileMeta meta = new UserFileMeta();
        meta.setId(po.getId());
        meta.setObjectKey(po.getObjectKey());
        meta.setOriginalName(po.getOriginalName());
        meta.setContentType(po.getContentType());
        meta.setBizType(po.getBizType());
        meta.setCreatedBy(po.getCreatedBy());
        return meta;
    }

    @Override
    public void deleteFileMetaById(long id) {
        fileMapper.deleteById(id);
    }

    /** 下一认证代际：当前值 +1。 */
    private static long nextAuthVersion(Long current) {
        return (current == null ? 0L : current) + 1L;
    }
}
