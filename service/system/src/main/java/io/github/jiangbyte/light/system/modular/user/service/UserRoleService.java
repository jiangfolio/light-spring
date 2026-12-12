package io.github.jiangbyte.light.system.modular.user.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.util.IdUtil;
import io.github.jiangbyte.light.system.core.support.DataScopeSupport;
import io.github.jiangbyte.light.system.core.support.ProtectSupport;
import io.github.jiangbyte.light.system.core.support.RbacCache;
import io.github.jiangbyte.light.system.core.support.ReauthSupport;
import io.github.jiangbyte.light.system.modular.role.entity.SysRole;
import io.github.jiangbyte.light.system.modular.role.mapper.SysRoleMapper;
import io.github.jiangbyte.light.system.modular.user.dto.UserBindRolesReq;
import io.github.jiangbyte.light.system.modular.user.entity.RelUserRole;
import io.github.jiangbyte.light.system.modular.user.entity.SysUser;
import io.github.jiangbyte.light.system.modular.user.mapper.RelUserRoleMapper;
import io.github.jiangbyte.light.system.modular.user.mapper.SysUserMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户角色绑定：幂等绑定与按角色解绑。
 */
@Service
@RequiredArgsConstructor
public class UserRoleService {

    private final RelUserRoleMapper userRoleMapper;
    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final ReauthSupport reauthSupport;
    private final ProtectSupport protectSupport;
    private final DataScopeSupport dataScopeSupport;
    private final RbacCache rbacCache;

    /**
     * 绑定角色：已存在的对跳过，缺失的插入（uk 约束兜底）。
     */
    @Transactional(rollbackFor = Exception.class)
    public void bind(UserBindRolesReq req) {
        // 1. 二次确认
        long operator = CurrentUser.userId();
        reauthSupport.require(operator);
        // 2. 校验用户存在且在数据范围内
        long userId = IdUtil.requireLong(req.getUserId(), "user_id");
        SysUser target = userMapper.selectById(userId);
        if (target == null) {
            throw BizException.badRequest("用户不存在");
        }
        dataScopeSupport.assertAllowUser(
                dataScopeSupport.resolve(operator),
                operator,
                userId,
                target.getOrgId() == null ? 0 : target.getOrgId());
        // 3. 解析并全量校验角色存在性（500 一批）
        List<Long> roleIds = IdUtil.parseIds(req.getRoleIds(), 1000);
        if (roleIds.isEmpty()) {
            throw BizException.badRequest("role_ids 不能为空");
        }
        List<SysRole> roles = new ArrayList<>();
        for (int i = 0; i < roleIds.size(); i += 500) {
            roles.addAll(roleMapper.selectByIds(roleIds.subList(i, Math.min(i + 500, roleIds.size()))));
        }
        if (roles.size() != roleIds.size()) {
            throw BizException.badRequest("存在无效的角色");
        }
        // 4. 保护角色 / 保护账号天花板
        protectSupport.assertCanMutateUser(operator, userId, true);
        protectSupport.assertCanAssignRoles(operator, roles);
        // 5. 查已绑定对，仅插入缺失部分（幂等）
        List<RelUserRole> existing =
                userRoleMapper.selectList(
                        new LambdaQueryWrapper<RelUserRole>()
                                .select(RelUserRole::getRoleId)
                                .eq(RelUserRole::getUserId, userId)
                                .in(RelUserRole::getRoleId, roleIds));
        Set<Long> boundRoleIds =
                existing.stream().map(RelUserRole::getRoleId).collect(Collectors.toSet());
        for (Long roleId : roleIds) {
            if (boundRoleIds.contains(roleId)) {
                continue;
            }
            RelUserRole rel = new RelUserRole();
            rel.setUserId(userId);
            rel.setRoleId(roleId);
            rel.setCreatedBy(operator);
            userRoleMapper.insert(rel);
        }
        io.github.jiangbyte.light.common.audit.AuditSummary.set("用户绑定角色");
        rbacCache.invalidateAfterCommit(userId);
    }

    /**
     * 解绑角色：按用户与角色集合删除（500 一批）。
     */
    @Transactional(rollbackFor = Exception.class)
    public void unbind(UserBindRolesReq req) {
        // 1. 二次确认
        long operator = CurrentUser.userId();
        reauthSupport.require(operator);
        // 2. 解析用户与角色
        if (StrUtil.isBlank(req.getUserId())) {
            throw BizException.badRequest("user_id 不能为空");
        }
        long userId = IdUtil.requireLong(req.getUserId(), "user_id");
        SysUser target = userMapper.selectById(userId);
        if (target == null) {
            throw BizException.badRequest("用户不存在");
        }
        dataScopeSupport.assertAllowUser(
                dataScopeSupport.resolve(operator),
                operator,
                userId,
                target.getOrgId() == null ? 0 : target.getOrgId());
        List<Long> roleIds = IdUtil.parseIds(req.getRoleIds(), 1000);
        if (roleIds.isEmpty()) {
            throw BizException.badRequest("role_ids 不能为空");
        }
        List<SysRole> roles = new ArrayList<>();
        for (int i = 0; i < roleIds.size(); i += 500) {
            roles.addAll(roleMapper.selectByIds(roleIds.subList(i, Math.min(i + 500, roleIds.size()))));
        }
        // 3. 保护账号不可被非超管解绑（对齐 gozero unbind：仅校验目标账号，不做分配天花板）
        protectSupport.assertCanMutateUser(operator, userId, true);
        // 4. 分批删除绑定关系
        for (int i = 0; i < roleIds.size(); i += 500) {
            userRoleMapper.delete(
                    new LambdaQueryWrapper<RelUserRole>()
                            .eq(RelUserRole::getUserId, userId)
                            .in(RelUserRole::getRoleId, roleIds.subList(i, Math.min(i + 500, roleIds.size()))));
        }
        io.github.jiangbyte.light.common.audit.AuditSummary.set("用户解绑角色");
        rbacCache.invalidateAfterCommit(userId);
    }
}
