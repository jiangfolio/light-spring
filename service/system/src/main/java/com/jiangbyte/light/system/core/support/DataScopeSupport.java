package com.jiangbyte.light.system.core.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiangbyte.light.common.exception.BizException;
import com.jiangbyte.light.system.modular.org.entity.SysOrg;
import com.jiangbyte.light.system.modular.org.mapper.SysOrgMapper;
import com.jiangbyte.light.system.modular.role.entity.RelRoleOrgs;
import com.jiangbyte.light.system.modular.role.entity.SysRole;
import com.jiangbyte.light.system.modular.role.mapper.RelRoleOrgsMapper;
import com.jiangbyte.light.system.modular.role.mapper.SysRoleMapper;
import com.jiangbyte.light.system.modular.user.entity.RelUserRole;
import com.jiangbyte.light.system.modular.user.entity.SysUser;
import com.jiangbyte.light.system.modular.user.mapper.RelUserRoleMapper;
import com.jiangbyte.light.system.modular.user.mapper.SysUserMapper;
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

  /** 解析用户数据范围并集。 */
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
        default -> {}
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
    if (needDept && userOrgId > 0) {
      orgIds.add(userOrgId);
    }
    if (needBelow && userOrgId > 0) {
      orgIds.add(userOrgId);
      orgIds.addAll(listDescendantIds(List.of(userOrgId)));
    }
    // 4. 仅本人且无组织集合
    if (orgIds.isEmpty() && needSelf) {
      return DataScopeResult.ofSelfOnly();
    }
    return DataScopeResult.ofOrgs(orgIds);
  }

  /** 目标用户是否在范围内。 */
  public void assertAllowUser(
      DataScopeResult scope, long selfUserId, long targetUserId, long targetOrgId) {
    if (scope == null || targetUserId <= 0) {
      throw BizException.forbidden("无数据权限");
    }
    if (scope.all()) {
      return;
    }
    if (scope.selfOnly()) {
      if (targetUserId == selfUserId) {
        return;
      }
      throw BizException.forbidden("无数据权限");
    }
    assertAllowOrg(scope, 0, targetOrgId);
  }

  /** 目标组织是否在范围内。 */
  public void assertAllowOrg(DataScopeResult scope, long selfOrgId, long targetOrgId) {
    if (scope == null || targetOrgId <= 0) {
      throw BizException.forbidden("无数据权限");
    }
    if (scope.all()) {
      return;
    }
    if (scope.selfOnly()) {
      if (selfOrgId > 0 && targetOrgId == selfOrgId) {
        return;
      }
      throw BizException.forbidden("无数据权限");
    }
    if (scope.orgIds().contains(targetOrgId)) {
      return;
    }
    throw BizException.forbidden("无数据权限");
  }

  /** 是否可访问 sys 文件（属主或全局）。 */
  public void assertAllowSysFile(long createdBy) {
    long opId = CurrentUser.userId();
    if (createdBy > 0 && opId == createdBy) {
      return;
    }
    DataScopeResult scope = resolve(opId);
    if (scope.all()) {
      return;
    }
    throw BizException.forbidden("无权限访问该文件");
  }

  /** 抬档/启用前：角色全部持有人须在操作者数据范围内。 */
  public void assertRoleHoldersInScope(long operatorId, long roleId) {
    DataScopeResult scope = resolve(operatorId);
    if (scope.all()) {
      return;
    }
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

  /** BFS 取子孙组织 ID（不含根自身）。 */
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

  /** 数据范围结果：全局 / 仅本人 / 组织集合（空集合表示无权限）。 */
  public record DataScopeResult(boolean all, boolean selfOnly, Set<Long> orgIds) {
    public static DataScopeResult ofAll() {
      return new DataScopeResult(true, false, Set.of());
    }

    public static DataScopeResult ofSelfOnly() {
      return new DataScopeResult(false, true, Set.of());
    }

    public static DataScopeResult ofOrgs(Set<Long> orgIds) {
      return new DataScopeResult(false, false, Set.copyOf(orgIds == null ? Set.of() : orgIds));
    }

    public static DataScopeResult empty() {
      return new DataScopeResult(false, false, Set.of());
    }
  }
}
