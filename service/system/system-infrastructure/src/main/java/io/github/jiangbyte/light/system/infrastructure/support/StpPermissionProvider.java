package io.github.jiangbyte.light.system.infrastructure.support;

import cn.dev33.satoken.stp.StpInterface;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.system.infrastructure.dao.resource.po.SysResource;
import io.github.jiangbyte.light.system.infrastructure.dao.resource.SysResourceMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.RelRoleResource;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.SysRole;
import io.github.jiangbyte.light.system.infrastructure.dao.role.RelRoleResourceMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.role.SysRoleMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.RelUserRole;
import io.github.jiangbyte.light.system.infrastructure.dao.user.RelUserRoleMapper;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Sa-Token 权限供给：用户 → 角色 → 资源 → 权限码（@SaCheckPermission 据此裁决）。 不做缓存，保证角色/资源变更即时生效。
 */
@Component
@RequiredArgsConstructor
public class StpPermissionProvider implements StpInterface {

    private final RelUserRoleMapper userRoleMapper;
    private final RelRoleResourceMapper roleResourceMapper;
    private final SysResourceMapper resourceMapper;
    private final SysRoleMapper roleMapper;
    private final RbacCache rbacCache;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        long userId = Long.parseLong(String.valueOf(loginId));
        // 1. 代际缓存两轮：命中即返回；未命中回源并在代际未变时回填（对齐 gozero ListPerms）
        for (int attempt = 0; attempt < 2; attempt++) {
            long gen = rbacCache.generation(userId);
            List<String> cached = rbacCache.getPerms(userId, gen);
            if (cached != null) {
                return cached;
            }
            List<String> codes = loadPermsFromDb(userId);
            if (rbacCache.generation(userId) != gen) {
                continue;
            }
            rbacCache.setPerms(userId, gen, codes);
            return codes;
        }
        return loadPermsFromDb(userId);
    }

    /**
     * 从库加载用户权限码：用户 → 启用角色 → 资源 → 权限码。
     */
    private List<String> loadPermsFromDb(long userId) {
        // 1. 取用户全部角色
        List<Long> roleIds = roleIdsOf(userId);
        if (roleIds.isEmpty()) {
            return List.of();
        }
        // 2. 角色批量取资源 ID（去重，500 一批）
        Set<Long> resourceIds = new LinkedHashSet<>();
        for (int i = 0; i < roleIds.size(); i += 500) {
            List<Long> chunk = roleIds.subList(i, Math.min(i + 500, roleIds.size()));
            List<RelRoleResource> rows =
                    roleResourceMapper.selectList(
                            new LambdaQueryWrapper<RelRoleResource>()
                                    .select(RelRoleResource::getResourceId)
                                    .in(RelRoleResource::getRoleId, chunk));
            rows.forEach(row -> resourceIds.add(row.getResourceId()));
        }
        if (resourceIds.isEmpty()) {
            return List.of();
        }
        // 3. 资源批量取启用状态下的权限码（500 一批）
        List<Long> idList = new ArrayList<>(resourceIds);
        Set<String> perms = new LinkedHashSet<>();
        for (int i = 0; i < idList.size(); i += 500) {
            List<Long> chunk = idList.subList(i, Math.min(i + 500, idList.size()));
            // 同时 select id：perm_code 为空时 MyBatis 默认会把整行映成 null
            List<SysResource> rows =
                    resourceMapper.selectList(
                            new LambdaQueryWrapper<SysResource>()
                                    .select(SysResource::getId, SysResource::getPermCode)
                                    .in(SysResource::getId, chunk)
                                    .eq(SysResource::getStatus, 1));
            rows.forEach(
                    row -> {
                        if (row != null && StrUtil.isNotBlank(row.getPermCode())) {
                            perms.add(row.getPermCode());
                        }
                    });
        }
        return new ArrayList<>(perms);
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        long userId = Long.parseLong(String.valueOf(loginId));
        // 1. 取用户全部启用角色 ID
        List<Long> roleIds = roleIdsOf(userId);
        if (roleIds.isEmpty()) {
            return List.of();
        }
        // 2. 按 ID 批量取角色编码（500 一批，与 roleIdsOf 一致，避免超长 IN）
        List<String> codes = new ArrayList<>();
        for (int i = 0; i < roleIds.size(); i += 500) {
            List<Long> chunk = roleIds.subList(i, Math.min(i + 500, roleIds.size()));
            roleMapper
                    .selectList(
                            new LambdaQueryWrapper<SysRole>()
                                    .select(SysRole::getCode)
                                    .in(SysRole::getId, chunk)
                                    .eq(SysRole::getStatus, 1))
                    .forEach(
                            row -> {
                                if (row != null && StrUtil.isNotBlank(row.getCode())) {
                                    codes.add(row.getCode());
                                }
                            });
        }
        return codes;
    }

    /**
     * 用户启用角色 ID（停用角色不参与权限/角色码供给）。
     */
    private List<Long> roleIdsOf(long userId) {
        List<Long> rawIds =
                userRoleMapper
                        .selectList(
                                new LambdaQueryWrapper<RelUserRole>()
                                        .select(RelUserRole::getRoleId)
                                        .eq(RelUserRole::getUserId, userId))
                        .stream()
                        .map(RelUserRole::getRoleId)
                        .distinct()
                        .toList();
        if (rawIds.isEmpty()) {
            return List.of();
        }
        List<Long> enabled = new ArrayList<>();
        for (int i = 0; i < rawIds.size(); i += 500) {
            List<Long> chunk = rawIds.subList(i, Math.min(i + 500, rawIds.size()));
            roleMapper
                    .selectList(
                            new LambdaQueryWrapper<SysRole>()
                                    .select(SysRole::getId)
                                    .in(SysRole::getId, chunk)
                                    .eq(SysRole::getStatus, 1))
                    .forEach(row -> enabled.add(row.getId()));
        }
        return enabled;
    }
}
