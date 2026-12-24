package io.github.jiangbyte.light.system.modular.role.service;

import java.util.Objects;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.core.CurrentUser;
import io.github.jiangbyte.light.common.core.exception.BizException;
import io.github.jiangbyte.light.common.core.util.SafeIn;
import io.github.jiangbyte.light.system.core.support.ProtectSupport;
import io.github.jiangbyte.light.system.core.support.RbacCache;
import io.github.jiangbyte.light.system.core.support.ReauthSupport;
import io.github.jiangbyte.light.system.modular.resource.entity.SysResource;
import io.github.jiangbyte.light.system.modular.resource.mapper.SysResourceMapper;
import io.github.jiangbyte.light.system.modular.role.param.RoleBindResourcesParam;
import io.github.jiangbyte.light.system.modular.role.entity.RelRoleResource;
import io.github.jiangbyte.light.system.modular.role.entity.SysRole;
import io.github.jiangbyte.light.system.modular.role.mapper.RelRoleResourceMapper;
import io.github.jiangbyte.light.system.modular.role.mapper.SysRoleMapper;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 角色资源绑定：绑定需二次确认；resource_type 取资源类型快照。
 */
@Service
@RequiredArgsConstructor
public class RoleResourceService {

    private final RelRoleResourceMapper roleResourceMapper;
    private final SysRoleMapper roleMapper;
    private final SysResourceMapper resourceMapper;
    private final ReauthSupport reauthSupport;
    private final ProtectSupport protectSupport;
    private final RbacCache rbacCache;

    /**
     * 绑定资源：需二次确认票据；已绑定的跳过。
     */
    @Transactional(rollbackFor = Exception.class)
    public void bind(RoleBindResourcesParam req) {
        // 1. 二次确认票据（一次性）
        long operator = CurrentUser.userId();
        reauthSupport.require(operator);
        // 2. 校验角色存在，非超管不可改保护角色
        long roleId = req.getRoleId();
        SysRole role = roleMapper.selectById(roleId);
        if (role == null) {
            throw BizException.badRequest("角色不存在");
        }
        protectSupport.assertCanMutateRole(operator, role, "");
        // 3. 全量校验资源存在性（SafeIn 分批）
        List<Long> resourceIds = req.getResourceIds();
        if (resourceIds.isEmpty()) {
            throw BizException.badRequest("resource_ids 不能为空");
        }
        // 3.1 非超管只能绑定自己已持有的资源
        protectSupport.assertCanBindResources(operator, resourceIds);
        Map<Long, SysResource> resources = new LinkedHashMap<>();
        SafeIn.query(resourceIds, resourceMapper::selectByIds)
                .forEach(row -> resources.put(row.getId(), row));
        if (resources.size() != resourceIds.size()) {
            throw BizException.badRequest("存在无效的资源");
        }
        // 4. 仅插入缺失的绑定对（幂等，uk 兜底）
        List<RelRoleResource> existing =
                SafeIn.query(
                        resourceIds,
                        chunk ->
                                roleResourceMapper.selectList(
                                        new LambdaQueryWrapper<RelRoleResource>()
                                                .select(RelRoleResource::getResourceId)
                                                .eq(RelRoleResource::getRoleId, roleId)
                                                .in(RelRoleResource::getResourceId, chunk)));
        Set<Long> bound =
                existing.stream().map(RelRoleResource::getResourceId).collect(Collectors.toSet());
        for (Long resourceId : resourceIds) {
            if (bound.contains(resourceId)) {
                continue;
            }
            RelRoleResource rel = new RelRoleResource();
            rel.setRoleId(roleId);
            rel.setResourceId(resourceId);
            rel.setResourceType(StrUtil.blankToDefault(resources.get(resourceId).getType(), ""));
            rel.setCreatedBy(operator);
            roleResourceMapper.insert(rel);
        }
        io.github.jiangbyte.light.common.core.audit.AuditSummary.set("角色绑定资源");
        rbacCache.invalidateUsersOfRole(roleId);
    }

    /**
     * 解绑资源：需二次确认；按角色与资源集合删除（SafeIn 分批）。
     */
    @Transactional(rollbackFor = Exception.class)
    public void unbind(RoleBindResourcesParam req) {
        // 1. 二次确认票据（一次性）
        reauthSupport.require(CurrentUser.userId());
        // 2. 解析角色与资源，非超管不可改保护角色
        long roleId = req.getRoleId();
        SysRole role = roleMapper.selectById(roleId);
        if (role == null) {
            throw BizException.badRequest("角色不存在");
        }
        protectSupport.assertCanMutateRole(CurrentUser.userId(), role, "");
        List<Long> resourceIds = req.getResourceIds();
        if (resourceIds.isEmpty()) {
            throw BizException.badRequest("resource_ids 不能为空");
        }
        // 3. 分批删除绑定关系
        SafeIn.forEach(
                resourceIds,
                chunk ->
                        roleResourceMapper.delete(
                                new LambdaQueryWrapper<RelRoleResource>()
                                        .eq(RelRoleResource::getRoleId, roleId)
                                        .in(RelRoleResource::getResourceId, chunk)));
        io.github.jiangbyte.light.common.core.audit.AuditSummary.set("角色解绑资源");
        rbacCache.invalidateUsersOfRole(roleId);
    }


}
