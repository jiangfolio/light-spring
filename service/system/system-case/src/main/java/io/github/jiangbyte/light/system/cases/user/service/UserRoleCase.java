package io.github.jiangbyte.light.system.cases.user.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.api.user.dto.UserBindRolesReq;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAuditPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.system.domain.user.adapter.repository.IUserRepository;
import io.github.jiangbyte.light.system.domain.user.model.entity.RoleEntity;
import io.github.jiangbyte.light.system.domain.user.model.entity.UserEntity;
import io.github.jiangbyte.light.system.domain.user.service.IUserService;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IDataScopePort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IProtectPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IRbacCachePort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IReauthPort;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.types.util.IdUtil;

import java.util.List;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户角色绑定：幂等绑定与按角色解绑。
 */
@Service
@RequiredArgsConstructor
public class UserRoleCase implements IUserRoleCase {

    private final IUserRepository repository;
    private final IUserService domainService;
    private final ICurrentUserPort currentUser;
    private final IAuditPort audit;
    private final IReauthPort reauthSupport;
    private final IProtectPort protectSupport;
    private final IDataScopePort dataScopeSupport;
    private final IRbacCachePort rbacCache;

    /**
     * 绑定角色：已存在的对跳过，缺失的插入（uk 约束兜底）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bind(UserBindRolesReq req) {
        // 1. 二次确认
        long operator = currentUser.userId();
        reauthSupport.require(operator);
        // 2. 校验用户存在且在数据范围内
        long userId = IdUtil.requireLong(req.getUserId(), "user_id");
        UserEntity target = repository.findById(userId);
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
        domainService.assertRoleIdsNotEmpty(roleIds);
        List<RoleEntity> roles = repository.findRolesByIds(roleIds);
        domainService.assertRolesExist(roleIds, roles);
        // 4. 保护角色 / 保护账号天花板
        protectSupport.assertCanMutateUser(operator, userId, true);
        protectSupport.assertCanAssignRoles(
                operator,
                roles.stream()
                        .map(
                                r ->
                                        new io.github.jiangbyte.light.system.domain.shared.model.valobj.RoleRef(
                                                r.getId(), r.getCode(), r.getDataScope()))
                        .toList());
        // 5. 查已绑定对，仅插入缺失部分（幂等）
        Set<Long> boundRoleIds = repository.findBoundRoleIds(userId, roleIds);
        for (Long roleId : roleIds) {
            if (boundRoleIds.contains(roleId)) {
                continue;
            }
            repository.saveUserRole(userId, roleId, operator);
        }
        audit.setSummary("用户绑定角色");
        rbacCache.invalidateAfterCommit(userId);
    }

    /**
     * 解绑角色：按用户与角色集合删除（500 一批）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unbind(UserBindRolesReq req) {
        // 1. 二次确认
        long operator = currentUser.userId();
        reauthSupport.require(operator);
        // 2. 解析用户与角色
        if (StrUtil.isBlank(req.getUserId())) {
            throw BizException.badRequest("user_id 不能为空");
        }
        long userId = IdUtil.requireLong(req.getUserId(), "user_id");
        UserEntity target = repository.findById(userId);
        if (target == null) {
            throw BizException.badRequest("用户不存在");
        }
        dataScopeSupport.assertAllowUser(
                dataScopeSupport.resolve(operator),
                operator,
                userId,
                target.getOrgId() == null ? 0 : target.getOrgId());
        List<Long> roleIds = IdUtil.parseIds(req.getRoleIds(), 1000);
        domainService.assertRoleIdsNotEmpty(roleIds);
        // 3. 保护账号不可被非超管解绑（对齐 gozero unbind：仅校验目标账号，不做分配天花板）
        protectSupport.assertCanMutateUser(operator, userId, true);
        // 4. 分批删除绑定关系
        repository.deleteUserRoles(userId, roleIds);
        audit.setSummary("用户解绑角色");
        rbacCache.invalidateAfterCommit(userId);
    }
}
