package io.github.jiangbyte.light.system.core.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.system.modular.role.entity.SysRole;
import io.github.jiangbyte.light.system.modular.role.mapper.SysRoleMapper;
import io.github.jiangbyte.light.system.modular.user.entity.RelUserRole;
import io.github.jiangbyte.light.system.modular.user.mapper.RelUserRoleMapper;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 保护账号 / 保护角色校验（对齐 gozero privceil）。 */
@Component
@RequiredArgsConstructor
public class ProtectSupport {

  public static final String CODE_SUPER_ADMIN = "super_admin";
  public static final long PROTECTED_USER_ID = 1L;

  private final RelUserRoleMapper userRoleMapper;
  private final SysRoleMapper roleMapper;

  /** 操作者是否持有超管角色。 */
  public boolean operatorIsSuper(long operatorUserId) {
    return userHasRoleCode(operatorUserId, CODE_SUPER_ADMIN);
  }

  /** 目标用户是否持有保护角色。 */
  public boolean targetIsProtected(long targetUserId) {
    return targetUserId == PROTECTED_USER_ID || userHasRoleCode(targetUserId, CODE_SUPER_ADMIN);
  }

  /** 非超管不可删改 / 解绑保护账号。 */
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

  /** 非超管不可分配 / 解绑保护角色。 */
  public void assertCanAssignRoles(long operatorUserId, List<SysRole> roles) {
    if (roles == null || roles.isEmpty()) {
      return;
    }
    boolean needSuper = roles.stream().anyMatch(r -> CODE_SUPER_ADMIN.equals(r.getCode()));
    if (!needSuper) {
      return;
    }
    if (!operatorIsSuper(operatorUserId)) {
      throw BizException.forbidden("无权分配保护角色");
    }
  }

  private boolean userHasRoleCode(long userId, String code) {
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
      return false;
    }
    List<SysRole> roles = new ArrayList<>();
    for (int i = 0; i < roleIds.size(); i += 500) {
      roles.addAll(
          roleMapper.selectList(
              new LambdaQueryWrapper<SysRole>()
                  .in(SysRole::getId, roleIds.subList(i, Math.min(i + 500, roleIds.size())))
                  .eq(SysRole::getStatus, 1)));
    }
    return roles.stream().anyMatch(r -> code.equals(r.getCode()));
  }
}
