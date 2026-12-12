package io.github.jiangbyte.light.system.cases.role.service;

import io.github.jiangbyte.light.system.api.role.dto.RoleBindResourcesReq;
import io.github.jiangbyte.light.system.domain.role.adapter.repository.IRoleRepository;
import io.github.jiangbyte.light.system.domain.role.model.entity.RoleEntity;
import io.github.jiangbyte.light.system.domain.role.service.IRoleService;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAuditPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IProtectPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IRbacCachePort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IReauthPort;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.types.util.IdUtil;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 角色资源绑定：绑定需二次确认；resource_type 取资源类型快照。
 */
@Service
@RequiredArgsConstructor
public class RoleResourceCase implements IRoleResourceCase {

    private final IRoleRepository repository;
    private final IRoleService domainService;
    private final ICurrentUserPort currentUser;
    private final IAuditPort audit;
    private final IReauthPort reauthSupport;
    private final IProtectPort protectSupport;
    private final IRbacCachePort rbacCache;

    /**
     * 绑定资源：需二次确认票据；已绑定的跳过。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bind(RoleBindResourcesReq req) {
        // 1. 二次确认票据（一次性）
        long operator = currentUser.userId();
        reauthSupport.require(operator);
        // 2. 校验角色存在，非超管不可改保护角色
        long roleId = IdUtil.requireLong(req.getRoleId(), "role_id");
        RoleEntity role = repository.findById(roleId);
        if (role == null) {
            throw BizException.badRequest("角色不存在");
        }
        domainService.assertCanMutateRole(role, protectSupport.operatorIsSuper(operator), "");
        // 3. 全量校验资源存在性（500 一批）
        List<Long> resourceIds = IdUtil.parseIds(req.getResourceIds(), 1000);
        domainService.assertResourceIdsPresent(resourceIds);
        // 3.1 非超管只能绑定自己已持有的资源（对齐 gozero AssertCanBindResources）
        protectSupport.assertCanBindResources(operator, resourceIds);
        if (repository.countExistingResources(resourceIds) != resourceIds.size()) {
            throw BizException.badRequest("存在无效的资源");
        }
        // 4. 仅插入缺失的绑定对（幂等，uk 兜底）
        repository.bindResources(roleId, resourceIds, operator);
        audit.setSummary("角色绑定资源");
        rbacCache.invalidateUsersOfRole(roleId);
    }

    /**
     * 解绑资源：需二次确认；按角色与资源集合删除（500 一批）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unbind(RoleBindResourcesReq req) {
        // 1. 二次确认票据（一次性）
        long operator = currentUser.userId();
        reauthSupport.require(operator);
        // 2. 解析角色与资源，非超管不可改保护角色
        long roleId = IdUtil.requireLong(req.getRoleId(), "role_id");
        RoleEntity role = repository.findById(roleId);
        if (role == null) {
            throw BizException.badRequest("角色不存在");
        }
        domainService.assertCanMutateRole(role, protectSupport.operatorIsSuper(operator), "");
        List<Long> resourceIds = IdUtil.parseIds(req.getResourceIds(), 1000);
        domainService.assertResourceIdsPresent(resourceIds);
        // 3. 分批删除绑定关系
        repository.unbindResources(roleId, resourceIds);
        audit.setSummary("角色解绑资源");
        rbacCache.invalidateUsersOfRole(roleId);
    }
}
