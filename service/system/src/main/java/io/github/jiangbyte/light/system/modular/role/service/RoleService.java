package io.github.jiangbyte.light.system.modular.role.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.page.PageQuery;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.IdResp;
import io.github.jiangbyte.light.common.response.IdsReq;
import io.github.jiangbyte.light.common.util.IdUtil;
import io.github.jiangbyte.light.system.core.support.DataScopeSupport;
import io.github.jiangbyte.light.system.core.support.ProtectSupport;
import io.github.jiangbyte.light.system.core.support.RbacCache;
import io.github.jiangbyte.light.system.core.support.ReauthSupport;
import io.github.jiangbyte.light.system.modular.org.mapper.SysOrgMapper;
import io.github.jiangbyte.light.system.modular.role.convert.RoleConvert;
import io.github.jiangbyte.light.system.modular.role.dto.RoleCreateReq;
import io.github.jiangbyte.light.system.modular.role.dto.RoleDetailQuery;
import io.github.jiangbyte.light.system.modular.role.dto.RoleItem;
import io.github.jiangbyte.light.system.modular.role.dto.RolePageQuery;
import io.github.jiangbyte.light.system.modular.role.dto.RoleUpdateReq;
import io.github.jiangbyte.light.system.modular.role.entity.RelRoleOrgs;
import io.github.jiangbyte.light.system.modular.role.entity.RelRoleResource;
import io.github.jiangbyte.light.system.modular.role.entity.SysRole;
import io.github.jiangbyte.light.system.modular.role.mapper.RelRoleOrgsMapper;
import io.github.jiangbyte.light.system.modular.role.mapper.RelRoleResourceMapper;
import io.github.jiangbyte.light.system.modular.role.mapper.SysRoleMapper;
import io.github.jiangbyte.light.system.modular.user.entity.RelUserRole;
import io.github.jiangbyte.light.system.modular.user.mapper.RelUserRoleMapper;

import java.util.ArrayList;
import java.util.HashMap;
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
public class RoleService {

    private static final List<Integer> DATA_SCOPES = List.of(1, 2, 3, 4, 5);

    private final SysRoleMapper roleMapper;
    private final RelRoleOrgsMapper roleOrgsMapper;
    private final RelRoleResourceMapper roleResourceMapper;
    private final RelUserRoleMapper userRoleMapper;
    private final SysOrgMapper orgMapper;
    private final DataScopeSupport dataScopeSupport;
    private final ProtectSupport protectSupport;
    private final ReauthSupport reauthSupport;
    private final RoleConvert roleConvert;
    private final RbacCache rbacCache;

    /**
     * 创建角色：编码唯一、数据范围合法；范围=4 时落指定部门。
     */
    public IdResp create(RoleCreateReq req) {
        // 1. 校验角色编码唯一
        assertCodeFree(req.getCode(), null);
        // 2. 校验数据范围 + 操作者天花板（不可授比自身更宽的范围）
        int dataScope = IdUtil.toInt(req.getDataScope(), "data_scope", 5);
        assertDataScope(dataScope);
        assertCanGrantDataScope(dataScope);
        // 2.1 指定部门须存在且不超操作者范围（对齐 gozero AssertGrantOrgsExist + AssertCanGrantScopeOrgs）
        assertGrantOrgs(CurrentUser.userId(), dataScope, req.getOrgIds());
        // 3. 落库角色
        long operator = CurrentUser.userId();
        SysRole role = new SysRole();
        role.setName(req.getName().trim());
        role.setCode(req.getCode().trim());
        role.setDataScope(dataScope);
        role.setRemark(StrUtil.blankToDefault(req.getRemark(), ""));
        role.setStatus(IdUtil.toInt(req.getStatus(), "status", 1));
        role.setCreatedBy(operator);
        role.setUpdatedBy(operator);
        roleMapper.insert(role);
        // 4. 数据范围=4 时绑定指定部门
        saveOrgs(role.getId(), dataScope, req.getOrgIds());
        return IdResp.of(role.getId());
    }

    /**
     * 删除角色：需二次确认；仍有用户绑定时拒绝；级联清理资源与部门关联。
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(IdsReq req) {
        // 1. 二次确认票据（一次性）
        reauthSupport.require(CurrentUser.userId());
        // 2. 解析并校验存在性
        List<Long> ids = IdUtil.parseIds(req.getIds(), 1000);
        if (ids.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        List<SysRole> roles = new ArrayList<>();
        for (int i = 0; i < ids.size(); i += 500) {
            roles.addAll(roleMapper.selectByIds(ids.subList(i, Math.min(i + 500, ids.size()))));
        }
        if (roles.size() != ids.size()) {
            throw BizException.badRequest("角色不存在");
        }
        // 2.1 非超管不可删除保护角色（对齐 gozero AssertCanMutateRoles）
        protectSupport.assertCanMutateRoles(CurrentUser.userId(), roles);
        // 3. 仍有用户绑定则拒绝
        Long bound =
                userRoleMapper.selectCount(
                        new LambdaQueryWrapper<RelUserRole>().in(RelUserRole::getRoleId, ids));
        if (bound != null && bound > 0) {
            throw BizException.badRequest("角色已绑定用户，无法删除");
        }
        // 4. 级联清理关联后删除角色
        for (int i = 0; i < ids.size(); i += 500) {
            List<Long> chunk = ids.subList(i, Math.min(i + 500, ids.size()));
            roleResourceMapper.delete(
                    new LambdaQueryWrapper<RelRoleResource>().in(RelRoleResource::getRoleId, chunk));
            roleOrgsMapper.delete(
                    new LambdaQueryWrapper<RelRoleOrgs>().in(RelRoleOrgs::getRoleId, chunk));
            roleMapper.deleteByIds(chunk);
        }
    }

    /**
     * 角色详情（含部门与资源 ID 列表）。
     */
    public RoleItem detail(RoleDetailQuery query) {
        // 1. 取角色
        long id = IdUtil.requireLong(query.getId(), "id");
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw BizException.badRequest("角色不存在");
        }
        // 2. 取指定部门与资源绑定
        List<Long> orgIds = orgIdsOfRoles(List.of(id)).getOrDefault(id, List.of());
        List<Long> resourceIds = resourceIdsOfRoles(List.of(id)).getOrDefault(id, List.of());
        return roleConvert.toItem(role, orgIds, resourceIds);
    }

    /**
     * 角色分页列表（关联批量补齐）。
     */
    public PageResult<RoleItem> page(RolePageQuery query) {
        // 1. 解析分页参数
        var page = PageQuery.of(query.getPage(), query.getPage_size());
        // 2. 组装过滤条件
        LambdaQueryWrapper<SysRole> wrapper =
                new LambdaQueryWrapper<SysRole>()
                        .like(StrUtil.isNotBlank(query.getName()), SysRole::getName, query.getName())
                        .eq(StrUtil.isNotBlank(query.getCode()), SysRole::getCode, query.getCode())
                        .eq(
                                StrUtil.isNotBlank(query.getStatus()),
                                SysRole::getStatus,
                                IdUtil.toInt(query.getStatus(), "status", 1))
                        .orderByDesc(SysRole::getId);
        Page<SysRole> result = roleMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
        List<SysRole> records = result.getRecords();
        // 3. 批量补齐部门与资源绑定
        List<Long> roleIds = records.stream().map(SysRole::getId).toList();
        Map<Long, List<Long>> orgMap = orgIdsOfRoles(roleIds);
        Map<Long, List<Long>> resourceMap = resourceIdsOfRoles(roleIds);
        return PageResult.of(
                records.stream()
                        .map(
                                role ->
                                        roleConvert.toItem(
                                                role,
                                                orgMap.getOrDefault(role.getId(), List.of()),
                                                resourceMap.getOrDefault(role.getId(), List.of())))
                        .toList(),
                page.page(),
                page.pageSize(),
                result.getTotal());
    }

    /**
     * 更新角色：编码不可撞车；数据范围与指定部门联动。
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(RoleUpdateReq req) {
        // 1. 存在性校验
        long id = IdUtil.requireLong(req.getId(), "id");
        SysRole current = roleMapper.selectById(id);
        if (current == null) {
            throw BizException.badRequest("角色不存在");
        }
        // 1.1 非超管不可改保护角色、不可改保护角色编码（对齐 gozero AssertCanMutateRole）
        long operatorId = CurrentUser.userId();
        protectSupport.assertCanMutateRole(operatorId, current, req.getCode());
        // 2. 编码唯一性校验
        if (StrUtil.isNotBlank(req.getCode())) {
            assertCodeFree(req.getCode(), id);
        }
        // 3. 数据范围合法性 + 天花板
        int dataScope = IdUtil.toInt(req.getDataScope(), "data_scope", 0);
        boolean scopeChanged = false;
        if (StrUtil.isNotBlank(req.getDataScope())) {
            assertDataScope(dataScope);
            assertCanGrantDataScope(dataScope);
            scopeChanged = current.getDataScope() == null || current.getDataScope() != dataScope;
        } else {
            // 改组织等字段时，亦不可维护自身无权持有的范围
            assertCanGrantDataScope(current.getDataScope() == null ? 0 : current.getDataScope());
        }
        boolean replaceOrgs = req.getOrgIds() != null || scopeChanged;
        Integer newStatus =
                StrUtil.isBlank(req.getStatus()) ? null : IdUtil.toInt(req.getStatus(), "status", 1);
        boolean enabling =
                newStatus != null
                        && newStatus == 1
                        && (current.getStatus() == null || current.getStatus() != 1);
        // 4. 抬档/改部门/启用：持有人须全在操作者范围内
        if (scopeChanged || replaceOrgs || enabling) {
            dataScopeSupport.assertRoleHoldersInScope(CurrentUser.userId(), id);
        }
        // 4.1 启用角色时须满足权限子集天花板（对齐 gozero re-enable AssertCanAssignRoles）
        if (enabling) {
            protectSupport.assertCanAssignRoles(operatorId, List.of(current));
        }
        // 5. 按需更新角色主体
        SysRole patch = new SysRole();
        patch.setId(id);
        patch.setName(StrUtil.blankToDefault(req.getName(), null));
        patch.setCode(StrUtil.blankToDefault(req.getCode(), null));
        patch.setDataScope(StrUtil.isBlank(req.getDataScope()) ? null : dataScope);
        patch.setRemark(StrUtil.blankToDefault(req.getRemark(), null));
        patch.setStatus(newStatus);
        patch.setUpdatedBy(CurrentUser.userId());
        roleMapper.updateById(patch);
        // 6. 部门绑定联动：范围!=4 清空；范围=4 且传入 org_ids 时全量替换
        Integer finalScope;
        if (StrUtil.isNotBlank(req.getDataScope())) {
            finalScope = dataScope;
        } else {
            finalScope = current.getDataScope();
        }
        // 6.1 指定部门校验：传入新组织须存在且在范围；未传则校验已绑组织仍在范围
        if (finalScope != null && finalScope == 4) {
            if (req.getOrgIds() != null) {
                assertGrantOrgs(operatorId, 4, req.getOrgIds());
            } else {
                List<Long> exist = orgIdsOfRoles(List.of(id)).getOrDefault(id, java.util.List.of());
                protectSupport.assertCanGrantScopeOrgs(
                        dataScopeSupport.resolve(operatorId), protectSupport.operatorOrgId(operatorId), exist);
            }
        }
        if (finalScope != null && finalScope != 4) {
            roleOrgsMapper.delete(new LambdaQueryWrapper<RelRoleOrgs>().eq(RelRoleOrgs::getRoleId, id));
        } else if (finalScope != null && finalScope == 4 && req.getOrgIds() != null) {
            roleOrgsMapper.delete(new LambdaQueryWrapper<RelRoleOrgs>().eq(RelRoleOrgs::getRoleId, id));
            saveOrgs(id, finalScope, req.getOrgIds());
        }
        // 角色范围/状态变更后失效持有人 RBAC 缓存（对齐 gozero InvalidateUsers）
        rbacCache.invalidateUsersOfRole(id);
    }

    /**
     * 落指定部门绑定（范围=4 时）。
     */
    private void saveOrgs(long roleId, int dataScope, List<String> orgIds) {
        // 1. 仅数据范围=4 需要部门绑定
        if (dataScope != 4 || orgIds == null || orgIds.isEmpty()) {
            return;
        }
        List<Long> ids = IdUtil.parseIds(orgIds, 1000);
        long operator = CurrentUser.userId();
        // 2. 逐条插入（去重后规模有限）
        for (Long orgId : ids) {
            RelRoleOrgs rel = new RelRoleOrgs();
            rel.setRoleId(roleId);
            rel.setOrgId(orgId);
            rel.setCreatedBy(operator);
            roleOrgsMapper.insert(rel);
        }
    }

    private void assertCodeFree(String code, Long selfId) {
        if (StrUtil.isBlank(code)) {
            return;
        }
        SysRole exist =
                roleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getCode, code.trim()));
        if (exist != null && (selfId == null || !exist.getId().equals(selfId))) {
            throw BizException.badRequest("角色编码已存在");
        }
    }

    private void assertDataScope(int dataScope) {
        if (!DATA_SCOPES.contains(dataScope)) {
            throw BizException.badRequest("data_scope 无效");
        }
    }

    /**
     * 数据范围天花板（对齐 gozero privceil.AssertCanGrantDataScope）：授予档位不得宽于操作者。 1本人 &lt; 2本部门 &lt; 3本部门及以下
     * &lt; 4指定部门 &lt; 5全局。
     */
    private void assertCanGrantDataScope(int grant) {
        long operatorId = CurrentUser.userId();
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
        if (dataScope != 4 || orgIds == null || orgIds.isEmpty()) {
            return;
        }
        List<Long> ids = IdUtil.parseIds(orgIds, 1000);
        if (ids.isEmpty()) {
            return;
        }
        Long exist =
                orgMapper.selectCount(
                        new LambdaQueryWrapper<io.github.jiangbyte.light.system.modular.org.entity.SysOrg>()
                                .in(io.github.jiangbyte.light.system.modular.org.entity.SysOrg::getId, ids));
        if (exist == null || exist.longValue() != ids.size()) {
            throw BizException.badRequest("指定部门不存在");
        }
        protectSupport.assertCanGrantScopeOrgs(
                dataScopeSupport.resolve(operatorId), protectSupport.operatorOrgId(operatorId), ids);
    }

    /**
     * 批量取角色指定部门（500 一批）。
     */
    private Map<Long, List<Long>> orgIdsOfRoles(List<Long> roleIds) {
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
                                            .computeIfAbsent(row.getRoleId(), key -> new ArrayList<>())
                                            .add(row.getOrgId()));
        }
        return result;
    }

    /**
     * 批量取角色资源（500 一批）。
     */
    private Map<Long, List<Long>> resourceIdsOfRoles(List<Long> roleIds) {
        Map<Long, List<Long>> result = new HashMap<>();
        if (roleIds == null || roleIds.isEmpty()) {
            return result;
        }
        for (int i = 0; i < roleIds.size(); i += 500) {
            List<Long> chunk = roleIds.subList(i, Math.min(i + 500, roleIds.size()));
            roleResourceMapper
                    .selectList(
                            new LambdaQueryWrapper<RelRoleResource>()
                                    .select(RelRoleResource::getRoleId, RelRoleResource::getResourceId)
                                    .in(RelRoleResource::getRoleId, chunk))
                    .forEach(
                            row ->
                                    result
                                            .computeIfAbsent(row.getRoleId(), key -> new ArrayList<>())
                                            .add(row.getResourceId()));
        }
        return result;
    }
}
