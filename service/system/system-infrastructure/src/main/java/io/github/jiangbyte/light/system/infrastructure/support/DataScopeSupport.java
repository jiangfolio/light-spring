package io.github.jiangbyte.light.system.infrastructure.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.infrastructure.auth.CurrentUser;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.system.infrastructure.dao.org.po.SysOrg;
import io.github.jiangbyte.light.system.infrastructure.dao.org.SysOrgMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.RelRoleOrgs;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.SysRole;
import io.github.jiangbyte.light.system.infrastructure.dao.role.RelRoleOrgsMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.role.SysRoleMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.RelUserRole;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.SysUser;
import io.github.jiangbyte.light.system.infrastructure.dao.user.RelUserRoleMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.user.SysUserMapper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 数据范围解析与校验（对齐 gozero RbacGuard.ResolveDataScope / datascope）。 1本人 / 2本部门 / 3本部门及以下 / 4指定部门 /
 * 5全局；多角色取并集，任一全局则全局。
 */
@Component
@RequiredArgsConstructor
public class DataScopeSupport {

    public static final int SCOPE_SELF = 1;
    public static final int SCOPE_DEPT = 2;
    public static final int SCOPE_DEPT_BELOW = 3;
    public static final int SCOPE_CUSTOM = 4;
    public static final int SCOPE_ALL = 5;

    private final RelUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final RelRoleOrgsMapper roleOrgsMapper;
    private final SysUserMapper userMapper;
    private final SysOrgMapper orgMapper;

    /**
     * 解析用户数据范围并集。
     */
    public DataScopeResult resolve(long userId) {
        // 1. 取启用角色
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
            return DataScopeResult.empty();
        }
        List<SysRole> roles = new ArrayList<>();
        for (int i = 0; i < roleIds.size(); i += 500) {
            roles.addAll(
                    roleMapper.selectList(
                            new LambdaQueryWrapper<SysRole>()
                                    .in(SysRole::getId, roleIds.subList(i, Math.min(i + 500, roleIds.size())))
                                    .eq(SysRole::getStatus, 1)));
        }
        if (roles.isEmpty()) {
            return DataScopeResult.empty();
        }
        // 2. 任一全局 → 全局
        for (SysRole role : roles) {
            if (role.getDataScope() != null && role.getDataScope() == SCOPE_ALL) {
                return DataScopeResult.ofAll();
            }
        }
        // 3. 并集：本人 / 本部门 / 本部门及以下 / 指定部门
        boolean needSelf = false;
        boolean needDept = false;
        boolean needBelow = false;
        List<Long> customRoleIds = new ArrayList<>();
        for (SysRole role : roles) {
            int scope = role.getDataScope() == null ? 0 : role.getDataScope();
            switch (scope) {
                case SCOPE_SELF -> needSelf = true;
                case SCOPE_DEPT -> needDept = true;
                case SCOPE_DEPT_BELOW -> needBelow = true;
                case SCOPE_CUSTOM -> customRoleIds.add(role.getId());
                default -> {
                }
            }
        }
        Set<Long> orgIds = new LinkedHashSet<>();
        if (!customRoleIds.isEmpty()) {
            for (int i = 0; i < customRoleIds.size(); i += 500) {
                roleOrgsMapper
                        .selectList(
                                new LambdaQueryWrapper<RelRoleOrgs>()
                                        .select(RelRoleOrgs::getOrgId)
                                        .in(
                                                RelRoleOrgs::getRoleId,
                                                customRoleIds.subList(i, Math.min(i + 500, customRoleIds.size()))))
                        .forEach(
                                row -> {
                                    if (row.getOrgId() != null && row.getOrgId() > 0) {
                                        orgIds.add(row.getOrgId());
                                    }
                                });
            }
        }
        long userOrgId = 0;
        if (needDept || needBelow || needSelf) {
            SysUser user = userMapper.selectById(userId);
            if (user != null && user.getOrgId() != null) {
                userOrgId = user.getOrgId();
            }
        }
        // 对齐 gozero：本部门/及以下 无条件纳入用户组织（无组织时以 0 参与，取根组织后代）
        if (needDept) {
            orgIds.add(userOrgId);
        }
        if (needBelow) {
            orgIds.add(userOrgId);
            orgIds.addAll(listDescendantIds(List.of(userOrgId)));
        }
        // 4. 仅本人且无组织集合
        if (orgIds.isEmpty() && needSelf) {
            return DataScopeResult.ofSelfOnly();
        }
        return DataScopeResult.ofOrgs(orgIds);
    }

    /**
     * 目标用户是否在范围内。
     */
    public void assertAllowUser(
            DataScopeResult scope, long selfUserId, long targetUserId, long targetOrgId) {
        // 1. 空范围或非法目标直接拒绝
        if (scope == null || targetUserId <= 0) {
            throw BizException.forbidden("无数据权限");
        }
        // 2. 按范围形态裁决：全局放行 / 仅本人比身份 / 组织集合委托组织校验
        switch (scope) {
            case DataScopeResult.All() -> {
            }
            case DataScopeResult.SelfOnly() -> {
                if (targetUserId != selfUserId) {
                    throw BizException.forbidden("无数据权限");
                }
            }
            case DataScopeResult.Orgs(var ignored) -> assertAllowOrg(scope, 0, targetOrgId);
        }
    }

    /**
     * 目标组织是否在范围内。
     */
    public void assertAllowOrg(DataScopeResult scope, long selfOrgId, long targetOrgId) {
        // 1. 空范围或非法目标直接拒绝
        if (scope == null || targetOrgId <= 0) {
            throw BizException.forbidden("无数据权限");
        }
        // 2. 按范围形态裁决：全局 / 本人部门 / 组织 ID 集合
        switch (scope) {
            case DataScopeResult.All() -> {
            }
            case DataScopeResult.SelfOnly() -> {
                if (!(selfOrgId > 0 && targetOrgId == selfOrgId)) {
                    throw BizException.forbidden("无数据权限");
                }
            }
            case DataScopeResult.Orgs(var orgIds) -> {
                if (!orgIds.contains(targetOrgId)) {
                    throw BizException.forbidden("无数据权限");
                }
            }
        }
    }

    /**
     * 是否可访问 sys 文件（属主或全局）。
     */
    public void assertAllowSysFile(long createdBy) {
        // 1. 属主本人直接放行
        long opId = CurrentUser.userId();
        if (createdBy > 0 && opId == createdBy) {
            return;
        }
        // 2. 非属主仅全局数据范围可访问
        DataScopeResult scope = resolve(opId);
        if (scope instanceof DataScopeResult.All) {
            return;
        }
        throw BizException.forbidden("无权限访问该文件");
    }

    /**
     * 抬档/启用前：角色全部持有人须在操作者数据范围内。
     */
    public void assertRoleHoldersInScope(long operatorId, long roleId) {
        // 1. 全局范围跳过持有人逐一校验
        DataScopeResult scope = resolve(operatorId);
        if (scope instanceof DataScopeResult.All) {
            return;
        }
        // 2. 收集角色持有人；无人绑定则直接返回
        List<Long> userIds =
                userRoleMapper
                        .selectList(
                                new LambdaQueryWrapper<RelUserRole>()
                                        .select(RelUserRole::getUserId)
                                        .eq(RelUserRole::getRoleId, roleId))
                        .stream()
                        .map(RelUserRole::getUserId)
                        .distinct()
                        .toList();
        if (userIds.isEmpty()) {
            return;
        }
        // 3. 分批拉用户组织并逐一断言在操作者范围内
        for (int i = 0; i < userIds.size(); i += 500) {
            List<SysUser> users =
                    userMapper.selectList(
                            new LambdaQueryWrapper<SysUser>()
                                    .select(SysUser::getId, SysUser::getOrgId)
                                    .in(SysUser::getId, userIds.subList(i, Math.min(i + 500, userIds.size()))));
            for (SysUser user : users) {
                long orgId = user.getOrgId() == null ? 0 : user.getOrgId();
                assertAllowUser(scope, operatorId, user.getId(), orgId);
            }
        }
    }

    /**
     * BFS 取子孙组织 ID（不含根自身）。
     */
    public Set<Long> listDescendantIds(List<Long> rootIds) {
        Set<Long> result = new HashSet<>();
        if (rootIds == null || rootIds.isEmpty()) {
            return result;
        }
        List<Long> frontier = new ArrayList<>(rootIds);
        while (!frontier.isEmpty()) {
            List<Long> next = new ArrayList<>();
            for (int i = 0; i < frontier.size(); i += 500) {
                List<Long> chunk = frontier.subList(i, Math.min(i + 500, frontier.size()));
                orgMapper
                        .selectList(
                                new LambdaQueryWrapper<SysOrg>()
                                        .select(SysOrg::getId)
                                        .in(SysOrg::getParentId, chunk))
                        .forEach(
                                row -> {
                                    if (result.add(row.getId())) {
                                        next.add(row.getId());
                                    }
                                });
            }
            frontier = next;
        }
        return result;
    }

    /**
     * 数据范围结果：全局 / 仅本人 / 组织集合（空集合表示无权限）。 密封层次保证断言与分页过滤可穷尽匹配。
     */
    public sealed interface DataScopeResult
            permits DataScopeResult.All, DataScopeResult.SelfOnly, DataScopeResult.Orgs {

        /**
         * 全局数据范围。
         */
        record All() implements DataScopeResult {
        }

        /**
         * 仅本人（无组织集合）。
         */
        record SelfOnly() implements DataScopeResult {
        }

        /**
         * 可见组织 ID 集合；空集合表示无权限。
         */
        record Orgs(Set<Long> orgIds) implements DataScopeResult {
            public Orgs {
                orgIds = Set.copyOf(orgIds == null ? Set.of() : orgIds);
            }
        }

        static DataScopeResult ofAll() {
            return new All();
        }

        static DataScopeResult ofSelfOnly() {
            return new SelfOnly();
        }

        static DataScopeResult ofOrgs(Set<Long> orgIds) {
            return new Orgs(orgIds);
        }

        static DataScopeResult empty() {
            return new Orgs(Set.of());
        }
    }
}
