package io.github.jiangbyte.light.system.cases.role.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.api.role.dto.RoleCreateReq;
import io.github.jiangbyte.light.system.api.role.dto.RoleDetailQuery;
import io.github.jiangbyte.light.system.api.role.dto.RoleItem;
import io.github.jiangbyte.light.system.api.role.dto.RolePageQuery;
import io.github.jiangbyte.light.system.api.role.dto.RoleUpdateReq;
import io.github.jiangbyte.light.system.cases.role.convert.RoleConvert;
import io.github.jiangbyte.light.system.domain.role.adapter.repository.IRoleRepository;
import io.github.jiangbyte.light.system.domain.role.model.entity.RoleEntity;
import io.github.jiangbyte.light.system.domain.role.service.IRoleService;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IDataScopePort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IProtectPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IRbacCachePort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IReauthPort;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.types.page.PageQuery;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;
import io.github.jiangbyte.light.types.util.IdUtil;

import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 角色管理：分页 / 详情 / 增改删（含数据范围部门绑定）。
 */
@Service
@RequiredArgsConstructor
public class RoleCase implements IRoleCase {

    private final IRoleRepository repository;
    private final IRoleService domainService;
    private final ICurrentUserPort currentUser;
    private final IDataScopePort dataScopeSupport;
    private final IProtectPort protectSupport;
    private final IReauthPort reauthSupport;
    private final RoleConvert roleConvert;
    private final IRbacCachePort rbacCache;

    /**
     * 创建角色：编码唯一、数据范围合法；范围=4 时落指定部门。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public IdResp create(RoleCreateReq req) {
        // 1. 校验角色编码唯一
        domainService.assertCodeFree(req.getCode(), null);
        // 2. 校验数据范围 + 操作者天花板（不可授比自身更宽的范围）
        int dataScope = IdUtil.toInt(req.getDataScope(), "data_scope", 5);
        domainService.assertDataScope(dataScope);
        assertCanGrantDataScope(dataScope);
        long operator = currentUser.userId();
        // 2.1 指定部门须存在且不超操作者范围（对齐 gozero AssertGrantOrgsExist + AssertCanGrantScopeOrgs）
        assertGrantOrgs(operator, dataScope, req.getOrgIds());
        // 3. 落库角色
        RoleEntity role = new RoleEntity();
        role.setName(req.getName().trim());
        role.setCode(req.getCode().trim());
        role.setDataScope(dataScope);
        role.setRemark(StrUtil.blankToDefault(req.getRemark(), ""));
        role.setStatus(IdUtil.toInt(req.getStatus(), "status", 1));
        role.setCreatedBy(operator);
        role.setUpdatedBy(operator);
        long id = repository.save(role);
        // 4. 数据范围=4 时绑定指定部门
        if (domainService.isCustomScope(dataScope)) {
            saveOrgs(id, req.getOrgIds(), operator);
        }
        return IdResp.of(id);
    }

    /**
     * 删除角色：需二次确认；仍有用户绑定时拒绝；级联清理资源与部门关联。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(IdsReq req) {
        // 1. 二次确认票据（一次性）
        long operatorId = currentUser.userId();
        reauthSupport.require(operatorId);
        // 2. 解析并校验存在性
        List<Long> ids = IdUtil.parseIds(req.getIds(), 1000);
        if (ids.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        List<RoleEntity> roles = repository.findByIds(ids);
        if (roles.size() != ids.size()) {
            throw BizException.badRequest("角色不存在");
        }
        // 2.1 非超管不可删除保护角色（对齐 gozero AssertCanMutateRoles）
        domainService.assertCanMutateRoles(roles, protectSupport.operatorIsSuper(operatorId));
        // 3. 仍有用户绑定则拒绝
        if (repository.existsUserBinding(ids)) {
            throw BizException.badRequest("角色已绑定用户，无法删除");
        }
        // 4. 级联清理关联后删除角色
        repository.deleteResourceBindingsByRoleIds(ids);
        repository.deleteOrgBindingsByRoleIds(ids);
        repository.deleteByIds(ids);
    }

    /**
     * 角色详情（含部门与资源 ID 列表）。
     */
    @Override
    public RoleItem detail(RoleDetailQuery query) {
        // 1. 取角色
        long id = IdUtil.requireLong(query.getId(), "id");
        RoleEntity role = repository.findById(id);
        if (role == null) {
            throw BizException.badRequest("角色不存在");
        }
        // 2. 取指定部门与资源绑定
        List<Long> orgIds =
                repository.findOrgIdsByRoleIds(List.of(id)).getOrDefault(id, List.of());
        List<Long> resourceIds =
                repository.findResourceIdsByRoleIds(List.of(id)).getOrDefault(id, List.of());
        return roleConvert.toItem(role, orgIds, resourceIds);
    }

    /**
     * 角色分页列表（关联批量补齐）。
     */
    @Override
    public PageResult<RoleItem> page(RolePageQuery query) {
        // 1. 解析分页参数与过滤条件
        var page = PageQuery.of(query.getPage(), query.getPage_size());
        Integer status =
                StrUtil.isBlank(query.getStatus())
                        ? null
                        : IdUtil.toInt(query.getStatus(), "status", 1);
        PageResult<RoleEntity> result =
                repository.page(page.page(), page.pageSize(), query.getName(), query.getCode(), status);
        // 2. 批量补齐部门与资源绑定
        List<Long> roleIds = result.getItems().stream().map(RoleEntity::getId).toList();
        Map<Long, List<Long>> orgMap = repository.findOrgIdsByRoleIds(roleIds);
        Map<Long, List<Long>> resourceMap = repository.findResourceIdsByRoleIds(roleIds);
        return PageResult.of(
                result.getItems().stream()
                        .map(
                                role ->
                                        roleConvert.toItem(
                                                role,
                                                orgMap.getOrDefault(role.getId(), List.of()),
                                                resourceMap.getOrDefault(role.getId(), List.of())))
                        .toList(),
                page.page(),
                page.pageSize(),
                Long.parseLong(result.getTotal()));
    }

    /**
     * 更新角色：编码不可撞车；数据范围与指定部门联动。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(RoleUpdateReq req) {
        // 1. 存在性校验
        long id = IdUtil.requireLong(req.getId(), "id");
        RoleEntity current = repository.findById(id);
        if (current == null) {
            throw BizException.badRequest("角色不存在");
        }
        // 1.1 非超管不可改保护角色、不可改保护角色编码（对齐 gozero AssertCanMutateRole）
        long operatorId = currentUser.userId();
        boolean operatorIsSuper = protectSupport.operatorIsSuper(operatorId);
        domainService.assertCanMutateRole(current, operatorIsSuper, req.getCode());
        // 2. 编码唯一性校验
        if (StrUtil.isNotBlank(req.getCode())) {
            domainService.assertCodeFree(req.getCode(), id);
        }
        // 3. 数据范围合法性 + 天花板
        int dataScope = IdUtil.toInt(req.getDataScope(), "data_scope", 0);
        boolean scopeChanged = false;
        if (StrUtil.isNotBlank(req.getDataScope())) {
            domainService.assertDataScope(dataScope);
            assertCanGrantDataScope(dataScope);
            scopeChanged = current.getDataScope() == null || current.getDataScope() != dataScope;
        } else {
            // 改组织等字段时，亦不可维护自身无权持有的范围
            assertCanGrantDataScope(current.getDataScope() == null ? 0 : current.getDataScope());
        }
        boolean replaceOrgs = req.getOrgIds() != null || scopeChanged;
        Integer newStatus =
                StrUtil.isBlank(req.getStatus())
                        ? null
                        : IdUtil.toInt(req.getStatus(), "status", 1);
        boolean enabling =
                newStatus != null
                        && newStatus == 1
                        && (current.getStatus() == null || current.getStatus() != 1);
        // 4. 抬档/改部门/启用：持有人须全在操作者范围内
        if (scopeChanged || replaceOrgs || enabling) {
            dataScopeSupport.assertRoleHoldersInScope(operatorId, id);
        }
        // 4.1 启用角色时须满足权限子集天花板（对齐 gozero re-enable AssertCanAssignRoles）
        if (enabling) {
            domainService.assertCanAssignProtectedRoles(List.of(current), operatorIsSuper);
            protectSupport.assertCanAssignRoles(
                    operatorId,
                    List.of(
                            new io.github.jiangbyte.light.system.domain.shared.model.valobj.RoleRef(
                                    current.getId(), current.getCode(), current.getDataScope())));
        }
        // 5. 按需更新角色主体
        RoleEntity patch = new RoleEntity();
        patch.setId(id);
        patch.setName(StrUtil.blankToDefault(req.getName(), null));
        patch.setCode(StrUtil.blankToDefault(req.getCode(), null));
        patch.setDataScope(StrUtil.isBlank(req.getDataScope()) ? null : dataScope);
        patch.setRemark(StrUtil.blankToDefault(req.getRemark(), null));
        patch.setStatus(newStatus);
        patch.setUpdatedBy(operatorId);
        repository.updateById(patch);
        // 6. 部门绑定联动：范围!=4 清空；范围=4 且传入 org_ids 时全量替换
        Integer finalScope =
                StrUtil.isNotBlank(req.getDataScope()) ? dataScope : current.getDataScope();
        // 6.1 指定部门校验：传入新组织须存在且在范围；未传则校验已绑组织仍在范围
        if (domainService.isCustomScope(finalScope)) {
            if (req.getOrgIds() != null) {
                assertGrantOrgs(operatorId, IDataScopePort.SCOPE_CUSTOM, req.getOrgIds());
            } else {
                List<Long> exist =
                        repository.findOrgIdsByRoleIds(List.of(id)).getOrDefault(id, List.of());
                protectSupport.assertCanGrantScopeOrgs(
                        dataScopeSupport.resolve(operatorId),
                        protectSupport.operatorOrgId(operatorId),
                        exist);
            }
        }
        if (finalScope != null && !domainService.isCustomScope(finalScope)) {
            repository.clearOrgBindings(id);
        } else if (domainService.isCustomScope(finalScope) && req.getOrgIds() != null) {
            replaceOrgs(id, req.getOrgIds(), operatorId);
        }
        // 角色范围/状态变更后失效持有人 RBAC 缓存（对齐 gozero InvalidateUsers）
        rbacCache.invalidateUsersOfRole(id);
    }

    /**
     * 落指定部门绑定（范围=4 时）。
     */
    private void saveOrgs(long roleId, List<String> orgIds, long operator) {
        // 1. 仅数据范围=4 需要部门绑定
        if (orgIds == null || orgIds.isEmpty()) {
            return;
        }
        // 2. 逐条插入（去重后规模有限）
        repository.replaceOrgBindings(roleId, IdUtil.parseIds(orgIds, 1000), operator);
    }

    /**
     * 全量替换指定部门绑定（先清后插）。
     */
    private void replaceOrgs(long roleId, List<String> orgIds, long operator) {
        repository.replaceOrgBindings(roleId, IdUtil.parseIds(orgIds, 1000), operator);
    }

    /**
     * 数据范围天花板（对齐 gozero privceil.AssertCanGrantDataScope）：授予档位不得宽于操作者。 1本人 &lt; 2本部门 &lt; 3本部门及以下
     * &lt; 4指定部门 &lt; 5全局。
     */
    private void assertCanGrantDataScope(int grant) {
        long operatorId = currentUser.userId();
        if (protectSupport.operatorIsSuper(operatorId)) {
            return;
        }
        protectSupport.assertCanGrantDataScope(
                dataScopeSupport.resolve(operatorId), protectSupport.maxDataScopeOf(operatorId), grant);
    }

    /**
     * 指定部门存在性 + 不超操作者范围（对齐 goAssertGrantOrgsExist + AssertCanGrantScopeOrgs）。
     */
    private void assertGrantOrgs(long operatorId, int dataScope, List<String> orgIds) {
        if (dataScope != IDataScopePort.SCOPE_CUSTOM || orgIds == null || orgIds.isEmpty()) {
            return;
        }
        List<Long> ids = IdUtil.parseIds(orgIds, 1000);
        if (ids.isEmpty()) {
            return;
        }
        if (repository.countExistingOrgs(ids) != ids.size()) {
            throw BizException.badRequest("指定部门不存在");
        }
        protectSupport.assertCanGrantScopeOrgs(
                dataScopeSupport.resolve(operatorId), protectSupport.operatorOrgId(operatorId), ids);
    }
}
