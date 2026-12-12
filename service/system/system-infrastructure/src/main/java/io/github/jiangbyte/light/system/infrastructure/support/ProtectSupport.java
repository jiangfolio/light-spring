package io.github.jiangbyte.light.system.infrastructure.support;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.system.infrastructure.dao.resource.po.SysResource;
import io.github.jiangbyte.light.system.infrastructure.dao.resource.SysResourceMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.RelRoleOrgs;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.RelRoleResource;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.SysRole;
import io.github.jiangbyte.light.system.infrastructure.dao.role.RelRoleOrgsMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.role.RelRoleResourceMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.role.SysRoleMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.RelUserRole;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.SysUser;
import io.github.jiangbyte.light.system.infrastructure.dao.user.RelUserRoleMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.user.SysUserMapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 保护账号 / 保护角色 / 权限天花板校验（对齐 gozero privceil）。
 *
 * <p>非超管操作者：分配角色的权限码必须 ⊆ 自身、数据范围不得宽于自身、自定义组织须全部落在自身范围内；
 * 资源/权限码只能操作自己已持有的；保护角色（super_admin）仅超管可删改/分配。
 */
@Component
@RequiredArgsConstructor
public class ProtectSupport {

    public static final String CODE_SUPER_ADMIN = "super_admin";
    public static final long PROTECTED_USER_ID = 1L;

    private final RelUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final RelRoleOrgsMapper roleOrgsMapper;
    private final RelRoleResourceMapper roleResourceMapper;
    private final SysResourceMapper resourceMapper;
    private final SysUserMapper userMapper;
    private final DataScopeSupport dataScopeSupport;
    private final StpPermissionProvider permissionProvider;

    /**
     * 操作者是否持有超管角色。
     */
    public boolean operatorIsSuper(long operatorUserId) {
        return userHasRoleCode(operatorUserId, CODE_SUPER_ADMIN);
    }

    /**
     * 目标用户是否持有保护角色（纯角色判定，对齐 gozero AssertCanMutateUsers）。
     */
    public boolean targetIsProtected(long targetUserId) {
        return userHasRoleCode(targetUserId, CODE_SUPER_ADMIN);
    }

    /**
     * 非超管不可删改 / 解绑保护账号。
     */
    public void assertCanMutateUser(long operatorUserId, long targetUserId, boolean allowSelf) {
        if (!allowSelf && operatorUserId == targetUserId) {
            throw BizException.forbidden("不能操作自己的账号");
        }
        if (!targetIsProtected(targetUserId)) {
            return;
        }
        if (!operatorIsSuper(operatorUserId)) {
            throw BizException.forbidden("无权操作保护账号");
        }
    }

    /**
     * 校验可分配角色（对齐 gozero AssertCanAssignRoles）：保护角色仅超管可赋；非超管还需满足 数据范围天花板、自定义组织子集、权限码子集三项。
     */
    public void assertCanAssignRoles(long operatorUserId, List<SysRole> roles) {
        if (roles == null || roles.isEmpty()) {
            return;
        }
        boolean isSuper = operatorIsSuper(operatorUserId);
        for (SysRole role : roles) {
            if (CODE_SUPER_ADMIN.equals(role.getCode()) && !isSuper) {
                throw BizException.forbidden("无权分配保护角色");
            }
        }
        if (isSuper) {
            return;
        }

        // 1. 数据范围天花板
        DataScopeSupport.DataScopeResult opScope = dataScopeSupport.resolve(operatorUserId);
        int opMax = maxDataScopeOf(operatorUserId);
        long opOrgId = operatorOrgId(operatorUserId);
        List<Long> customRoleIds = new ArrayList<>();
        for (SysRole role : roles) {
            int grant = role.getDataScope() == null ? 0 : role.getDataScope();
            assertCanGrantDataScope(opScope, opMax, grant);
            if (grant == DataScopeSupport.SCOPE_CUSTOM) {
                customRoleIds.add(role.getId());
            }
        }
        if (!customRoleIds.isEmpty()) {
            Map<Long, List<Long>> orgMap = roleOrgIdsByRoleIds(customRoleIds);
            for (Long rid : customRoleIds) {
                assertCanGrantScopeOrgs(opScope, opOrgId, orgMap.getOrDefault(rid, List.of()));
            }
        }

        // 2. 权限码 ⊆ 操作者
        Set<String> opPerms =
                new HashSet<>(permissionProvider.getPermissionList(operatorUserId, "login"));
        if (opPerms.isEmpty()) {
            opPerms = new HashSet<>(listPermCodes(operatorUserId));
        }
        Map<Long, Set<String>> permByRole =
                permCodesByRoleIds(roles.stream().map(SysRole::getId).toList());
        for (SysRole role : roles) {
            for (String code : permByRole.getOrDefault(role.getId(), Set.of())) {
                if (StrUtil.isNotBlank(code) && !opPerms.contains(code)) {
                    throw BizException.forbidden("不能分配超出自身权限的角色");
                }
            }
        }
    }

    /**
     * 非超管只能写入自己已持有的权限码（对齐 gozero AssertCanSetPermCode）。
     */
    public void assertCanSetPermCode(long operatorUserId, String permCode) {
        if (StrUtil.isBlank(permCode)) {
            return;
        }
        if (operatorIsSuper(operatorUserId)) {
            return;
        }
        if (!listPermCodes(operatorUserId).contains(permCode.trim())) {
            throw BizException.forbidden("不能设置超出自身权限的权限码");
        }
    }

    /**
     * 校验可绑定资源 ⊆ 操作者资源（超管豁免，对齐 gozero AssertCanBindResources）。
     */
    public void assertCanBindResources(long operatorUserId, List<Long> resourceIds) {
        if (resourceIds == null || resourceIds.isEmpty()) {
            return;
        }
        if (operatorIsSuper(operatorUserId)) {
            return;
        }
        Set<Long> owned = ownedResourceIds(operatorUserId);
        for (Long rid : resourceIds) {
            if (rid != null && !owned.contains(rid)) {
                throw BizException.forbidden("不能绑定超出自身资源的权限");
            }
        }
    }

    /**
     * 非超管只能删改自己角色资源树内的资源（对齐 gozero AssertCanMutateResources）。
     */
    public void assertCanMutateResources(long operatorUserId, List<Long> resourceIds) {
        if (operatorIsSuper(operatorUserId)) {
            return;
        }
        assertCanBindResources(operatorUserId, resourceIds);
    }

    /**
     * 非超管不可删改保护角色、不可修改保护角色编码（对齐 gozero AssertCanMutateRole）。
     */
    public void assertCanMutateRole(long operatorUserId, SysRole role, String newCode) {
        if (role == null) {
            throw BizException.of(404, "角色不存在");
        }
        boolean protectedNow = CODE_SUPER_ADMIN.equals(role.getCode());
        boolean protectedNew = StrUtil.isNotBlank(newCode) && CODE_SUPER_ADMIN.equals(newCode);
        if (!protectedNow && !protectedNew) {
            return;
        }
        if (!operatorIsSuper(operatorUserId)) {
            throw BizException.forbidden("无权变更保护角色");
        }
        if (StrUtil.isNotBlank(newCode) && !newCode.equals(role.getCode()) && protectedNow) {
            throw BizException.forbidden("保护角色编码不可修改");
        }
    }

    /**
     * 批量删改角色前校验（对齐 gozero AssertCanMutateRoles）。
     */
    public void assertCanMutateRoles(long operatorUserId, List<SysRole> roles) {
        if (roles == null || roles.isEmpty()) {
            return;
        }
        for (SysRole role : roles) {
            assertCanMutateRole(operatorUserId, role, "");
        }
    }

    /**
     * 授予的数据范围不得宽于操作者（对齐 gozero AssertCanGrantDataScope）。 Custom 的具体组织另走 {@link
     * #assertCanGrantScopeOrgs}。
     */
    public void assertCanGrantDataScope(
            DataScopeSupport.DataScopeResult opScope, int opMax, int grant) {
        // 1. 全局操作者可授任意档
        if (opScope instanceof DataScopeSupport.DataScopeResult.All) {
            return;
        }
        if (opMax == DataScopeSupport.SCOPE_ALL) {
            return;
        }
        // 2. 非全局不可授全局
        if (grant == DataScopeSupport.SCOPE_ALL) {
            throw BizException.forbidden("无权授予全局数据范围");
        }
        // 3. 仅本人：只能授本人
        if (opScope instanceof DataScopeSupport.DataScopeResult.SelfOnly) {
            if (grant != DataScopeSupport.SCOPE_SELF) {
                throw BizException.forbidden("无权授予该数据范围");
            }
            return;
        }
        if (opMax == DataScopeSupport.SCOPE_SELF) {
            if (grant != DataScopeSupport.SCOPE_SELF) {
                throw BizException.forbidden("无权授予该数据范围");
            }
            return;
        }
        // 4. 指定部门档：允许有组织可见性的操作者授予，组织集合另检
        if (grant == DataScopeSupport.SCOPE_CUSTOM) {
            boolean orgVisible =
                    opScope instanceof DataScopeSupport.DataScopeResult.Orgs orgs && !orgs.orgIds().isEmpty();
            if (opMax < DataScopeSupport.SCOPE_DEPT && !orgVisible) {
                throw BizException.forbidden("无权授予指定部门范围");
            }
            return;
        }
        if ((grant == DataScopeSupport.SCOPE_DEPT || grant == DataScopeSupport.SCOPE_DEPT_BELOW)
                && opMax == DataScopeSupport.SCOPE_CUSTOM) {
            throw BizException.forbidden("无权授予该数据范围");
        }
        // 5. Self/Dept/DeptAndBelow：档位不得高于操作者
        if (opMax < grant) {
            throw BizException.forbidden("无权授予该数据范围");
        }
    }

    /**
     * 指定部门必须全部落在操作者数据范围内（对齐 gozero AssertCanGrantScopeOrgs）。
     */
    public void assertCanGrantScopeOrgs(
            DataScopeSupport.DataScopeResult opScope, long operatorOrgId, List<Long> orgIds) {
        if (orgIds == null || orgIds.isEmpty()) {
            return;
        }
        for (Long id : orgIds) {
            if (id == null || id <= 0) {
                continue;
            }
            try {
                dataScopeSupport.assertAllowOrg(opScope, operatorOrgId, id);
            } catch (BizException ex) {
                throw BizException.forbidden("不能授予超出自身数据范围的组织");
            }
        }
    }

    /**
     * 操作者启用角色的最高数据范围档位（任一全局即全局）。
     */
    public int maxDataScopeOf(long userId) {
        int max = 0;
        for (SysRole role : enabledRolesOf(userId)) {
            int ds = role.getDataScope() == null ? 0 : role.getDataScope();
            if (ds == DataScopeSupport.SCOPE_ALL) {
                return ds;
            }
            if (ds > max) {
                max = ds;
            }
        }
        return max;
    }

    /**
     * 操作者的组织 ID（0 表示无组织）。
     */
    public long operatorOrgId(long userId) {
        SysUser user = userMapper.selectById(userId);
        return user == null || user.getOrgId() == null ? 0 : user.getOrgId();
    }

    /**
     * 用户启用角色权限码集合（用户 → 启用角色 → 资源 → 权限码）。
     */
    public List<String> listPermCodes(long userId) {
        return permissionProvider.getPermissionList(userId, "login");
    }

    /**
     * 操作者持有的资源 ID 集合（用户 → 角色 → 资源）。
     */
    private Set<Long> ownedResourceIds(long userId) {
        List<Long> roleIds = roleIdsOf(userId);
        Set<Long> ids = new LinkedHashSet<>();
        for (int i = 0; i < roleIds.size(); i += 500) {
            List<Long> chunk = roleIds.subList(i, Math.min(i + 500, roleIds.size()));
            roleResourceMapper
                    .selectList(
                            new LambdaQueryWrapper<RelRoleResource>()
                                    .select(RelRoleResource::getResourceId)
                                    .in(RelRoleResource::getRoleId, chunk))
                    .forEach(row -> ids.add(row.getResourceId()));
        }
        return ids;
    }

    /**
     * 按角色 ID 取权限码集合（角色 → 资源 → 启用资源上的 perm_code）。
     */
    private Map<Long, Set<String>> permCodesByRoleIds(List<Long> roleIds) {
        Map<Long, Set<String>> result = new HashMap<>();
        if (roleIds == null || roleIds.isEmpty()) {
            return result;
        }
        Map<Long, Set<Long>> roleResources = new HashMap<>();
        Set<Long> allResourceIds = new LinkedHashSet<>();
        for (int i = 0; i < roleIds.size(); i += 500) {
            List<Long> chunk = roleIds.subList(i, Math.min(i + 500, roleIds.size()));
            roleResourceMapper
                    .selectList(
                            new LambdaQueryWrapper<RelRoleResource>()
                                    .select(RelRoleResource::getRoleId, RelRoleResource::getResourceId)
                                    .in(RelRoleResource::getRoleId, chunk))
                    .forEach(
                            row -> {
                                roleResources
                                        .computeIfAbsent(row.getRoleId(), k -> new LinkedHashSet<>())
                                        .add(row.getResourceId());
                                allResourceIds.add(row.getResourceId());
                            });
        }
        Map<Long, String> permByResource = new HashMap<>();
        List<Long> idList = new ArrayList<>(allResourceIds);
        for (int i = 0; i < idList.size(); i += 500) {
            List<Long> chunk = idList.subList(i, Math.min(i + 500, idList.size()));
            resourceMapper
                    .selectList(
                            new LambdaQueryWrapper<SysResource>()
                                    .select(SysResource::getId, SysResource::getPermCode)
                                    .in(SysResource::getId, chunk)
                                    .eq(SysResource::getStatus, 1))
                    .forEach(row -> permByResource.put(row.getId(), row.getPermCode()));
        }
        for (Map.Entry<Long, Set<Long>> entry : roleResources.entrySet()) {
            Set<String> perms = new HashSet<>();
            for (Long rid : entry.getValue()) {
                String code = permByResource.get(rid);
                if (StrUtil.isNotBlank(code)) {
                    perms.add(code);
                }
            }
            result.put(entry.getKey(), perms);
        }
        return result;
    }

    /**
     * 按角色 ID 取自定义数据范围组织（角色 → 组织 ID）。
     */
    private Map<Long, List<Long>> roleOrgIdsByRoleIds(List<Long> roleIds) {
        Map<Long, List<Long>> result = new HashMap<>();
        if (roleIds == null || roleIds.isEmpty()) {
            return result;
        }
        for (int i = 0; i < roleIds.size(); i += 500) {
            List<Long> chunk = roleIds.subList(i, Math.min(i + 500, roleIds.size()));
            roleOrgsMapper
                    .selectList(
                            new LambdaQueryWrapper<RelRoleOrgs>()
                                    .select(RelRoleOrgs::getRoleId, RelRoleOrgs::getOrgId)
                                    .in(RelRoleOrgs::getRoleId, chunk))
                    .forEach(
                            row ->
                                    result
                                            .computeIfAbsent(row.getRoleId(), k -> new ArrayList<>())
                                            .add(row.getOrgId() == null ? 0L : row.getOrgId()));
        }
        return result;
    }

    private List<SysRole> enabledRolesOf(long userId) {
        List<Long> roleIds = roleIdsOf(userId);
        List<SysRole> roles = new ArrayList<>();
        for (int i = 0; i < roleIds.size(); i += 500) {
            roles.addAll(
                    roleMapper.selectList(
                            new LambdaQueryWrapper<SysRole>()
                                    .in(SysRole::getId, roleIds.subList(i, Math.min(i + 500, roleIds.size())))
                                    .eq(SysRole::getStatus, 1)));
        }
        return roles;
    }

    private List<Long> roleIdsOf(long userId) {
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

    private boolean userHasRoleCode(long userId, String code) {
        List<Long> roleIds = roleIdsOf(userId);
        if (roleIds.isEmpty()) {
            return false;
        }
        for (int i = 0; i < roleIds.size(); i += 500) {
            List<SysRole> roles =
                    roleMapper.selectList(
                            new LambdaQueryWrapper<SysRole>()
                                    .in(SysRole::getId, roleIds.subList(i, Math.min(i + 500, roleIds.size())))
                                    .eq(SysRole::getStatus, 1));
            if (roles.stream().anyMatch(r -> code.equals(r.getCode()))) {
                return true;
            }
        }
        return false;
    }
}
