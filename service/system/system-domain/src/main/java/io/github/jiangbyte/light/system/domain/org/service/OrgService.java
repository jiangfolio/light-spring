package io.github.jiangbyte.light.system.domain.org.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.domain.org.adapter.repository.IOrgRepository;
import io.github.jiangbyte.light.system.domain.org.model.entity.OrgEntity;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAuditPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IDataScopePort;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.types.page.PageQuery;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.util.IdUtil;

import java.util.List;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 组织领域服务实现：编码唯一性、父级存在性与树形成环校验，以及组织管理用例。
 */
@Service
@RequiredArgsConstructor
public class OrgService implements IOrgService {

    private final IOrgRepository repository;
    private final IAuditPort audit;
    private final ICurrentUserPort currentUser;
    private final IDataScopePort dataScopeSupport;

    @Override
    public void assertCodeFree(String code, Long selfId) {
        if (StrUtil.isBlank(code)) {
            return;
        }
        OrgEntity exist = repository.findByCode(code.trim());
        if (exist != null && (selfId == null || !exist.getId().equals(selfId))) {
            throw BizException.badRequest("组织编码已存在");
        }
    }

    @Override
    public void assertParentExists(long parentId) {
        if (parentId > 0 && repository.findById(parentId) == null) {
            throw BizException.badRequest("上级组织不存在");
        }
    }

    @Override
    public void assertParentNotSelf(long id, long parentId) {
        if (parentId == id) {
            throw BizException.badRequest("父组织不能是自身");
        }
    }

    @Override
    public void assertParentNotDescendant(long id, long parentId) {
        Set<Long> descendants = repository.findDescendantIds(id);
        if (descendants.contains(parentId)) {
            throw BizException.badRequest("父组织不能是自身的子节点");
        }
    }

    @Override
    public void assertDeletable(List<Long> ids) {
        if (repository.existsChildrenByParentIds(ids)) {
            throw BizException.badRequest("组织存在子节点，无法删除");
        }
        if (repository.existsUsersByOrgIds(ids)) {
            throw BizException.badRequest("组织下仍有用户，无法删除");
        }
    }

    @Override
    public OrgEntity create(
            String parentId, String name, String code, String sort, String status) {
        // 1. 校验编码唯一
        assertCodeFree(code, null);
        // 2. 校验父组织存在（0 为根）
        long parentIdValue = IdUtil.toLong(parentId, "parent_id", 0);
        assertParentExists(parentIdValue);
        // 2.1 数据范围：父组织须可见；根组织仅全局可建（对齐 gozero AllowOrg）
        long operatorId = currentUser.userId();
        IDataScopePort.DataScopeResult scope = dataScopeSupport.resolve(operatorId);
        long selfOrgId = repository.findUserOrgId(operatorId);
        if (parentIdValue > 0) {
            dataScopeSupport.assertAllowOrg(scope, selfOrgId, parentIdValue);
        } else if (!(scope instanceof IDataScopePort.DataScopeResult.All)) {
            throw BizException.forbidden("无数据权限");
        }
        // 3. 落库
        OrgEntity org = new OrgEntity();
        org.setParentId(parentIdValue);
        org.setName(name.trim());
        org.setCode(code.trim());
        org.setSort(IdUtil.toInt(sort, "sort", 0));
        org.setStatus(IdUtil.toInt(status, "status", 1));
        org.setCreatedBy(operatorId);
        org.setUpdatedBy(operatorId);
        org.setId(repository.save(org));
        audit.setSummary("创建组织「" + org.getName() + "」");
        return org;
    }

    @Override
    public OrgEntity detail(String id) {
        long idValue = IdUtil.requireLong(id, "id");
        OrgEntity org = repository.findById(idValue);
        if (org == null) {
            throw BizException.of(404, "组织不存在");
        }
        // 数据范围：目标组织须可见（对齐 gozero AllowOrg）
        long operatorId = currentUser.userId();
        dataScopeSupport.assertAllowOrg(
                dataScopeSupport.resolve(operatorId), repository.findUserOrgId(operatorId), idValue);
        return org;
    }

    @Override
    public PageResult<OrgEntity> page(
            String page, String pageSize, String name, String code, String status) {
        // 1. 解析分页参数
        var resolved = PageQuery.of(page, pageSize);
        // 2. 数据范围过滤：范围为空直接返回空页（对齐 gozero ForOrgPage）
        long operatorId = currentUser.userId();
        Set<Long> visibleOrgIds =
                visibleOrgIds(
                        dataScopeSupport.resolve(operatorId),
                        repository.findUserOrgId(operatorId));
        // 3. 组装过滤条件
        Integer statusValue =
                StrUtil.isBlank(status) ? null : IdUtil.toInt(status, "status", 1);
        PageResult<OrgEntity> result =
                repository.page(
                        resolved.page(),
                        resolved.pageSize(),
                        visibleOrgIds,
                        name,
                        code,
                        statusValue);
        return PageResult.of(
                result.getItems(),
                resolved.page(),
                resolved.pageSize(),
                Long.parseLong(result.getTotal()));
    }

    @Override
    public List<OrgEntity> tree(String name, String code, String status) {
        // 1. 数据范围过滤：范围为空直接返回空树（对齐 gozero ForOrgPage）
        long operatorId = currentUser.userId();
        Set<Long> visibleOrgIds =
                visibleOrgIds(
                        dataScopeSupport.resolve(operatorId),
                        repository.findUserOrgId(operatorId));
        // 2. 一次性拉取过滤后的全量组织（组织规模天然有界）
        Integer statusValue =
                StrUtil.isBlank(status) ? null : IdUtil.toInt(status, "status", 1);
        return repository.list(visibleOrgIds, name, code, statusValue);
    }

    @Override
    public void update(
            String id,
            String parentId,
            String name,
            String code,
            String sort,
            String status) {
        // 1. 存在性校验
        long idValue = IdUtil.requireLong(id, "id");
        OrgEntity exist = repository.findById(idValue);
        if (exist == null) {
            throw BizException.of(404, "组织不存在");
        }
        // 2. 数据范围：目标组织须可见
        long operatorId = currentUser.userId();
        IDataScopePort.DataScopeResult scope = dataScopeSupport.resolve(operatorId);
        long selfOrgId = repository.findUserOrgId(operatorId);
        dataScopeSupport.assertAllowOrg(scope, selfOrgId, idValue);
        // 3. 编码唯一性校验
        if (StrUtil.isNotBlank(code)) {
            assertCodeFree(code, idValue);
        }
        // 4. 父级调整：不能为自身；非全局禁止摘根；新父须在范围内且不成环
        if (StrUtil.isNotBlank(parentId)) {
            long parentIdValue = IdUtil.toLong(parentId, "parent_id", 0);
            assertParentNotSelf(idValue, parentIdValue);
            if (parentIdValue == 0) {
                if (!(scope instanceof IDataScopePort.DataScopeResult.All)) {
                    throw BizException.forbidden("无数据权限");
                }
            } else {
                dataScopeSupport.assertAllowOrg(scope, selfOrgId, parentIdValue);
                assertParentNotDescendant(idValue, parentIdValue);
                assertParentExists(parentIdValue);
            }
        }
        // 5. 按需更新
        OrgEntity patch = new OrgEntity();
        patch.setId(idValue);
        patch.setParentId(
                StrUtil.isBlank(parentId)
                        ? null
                        : IdUtil.toLong(parentId, "parent_id", 0));
        patch.setName(StrUtil.blankToDefault(name, null));
        patch.setCode(StrUtil.blankToDefault(code, null));
        patch.setSort(StrUtil.isBlank(sort) ? null : IdUtil.toInt(sort, "sort", 0));
        patch.setStatus(
                StrUtil.isBlank(status) ? null : IdUtil.toInt(status, "status", 1));
        patch.setUpdatedBy(operatorId);
        repository.updateById(patch);
        audit.setSummary("更新组织「" + StrUtil.blankToDefault(name, exist.getName()) + "」");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<String> rawIds) {
        // 1. 解析并去重 ID，空列表直接返回
        List<Long> ids = IdUtil.parseIds(rawIds, 1000);
        if (ids.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        // 2. 全量校验存在性（分批拉取，逐批校验）
        List<OrgEntity> orgs = repository.findByIds(ids);
        if (orgs.size() != ids.size()) {
            throw BizException.of(404, "组织不存在");
        }
        // 2.1 数据范围：目标组织须全部可见（对齐 gozero AllowOrg）
        long operatorId = currentUser.userId();
        IDataScopePort.DataScopeResult scope = dataScopeSupport.resolve(operatorId);
        long selfOrgId = repository.findUserOrgId(operatorId);
        for (OrgEntity org : orgs) {
            dataScopeSupport.assertAllowOrg(scope, selfOrgId, org.getId());
        }
        // 3. 存在子节点或用户挂载则拒绝
        assertDeletable(ids);
        // 4. 分批物理删除
        repository.deleteByIds(ids);
        audit.setSummary("删除组织 " + ids.size() + " 个");
    }

    /**
     * 数据范围 → 仓储可见组织集合：null 表示不受限，空集合表示无可见组织。
     */
    private Set<Long> visibleOrgIds(
            IDataScopePort.DataScopeResult scope, long selfOrgId) {
        if (scope instanceof IDataScopePort.DataScopeResult.All) {
            return null;
        }
        if (scope instanceof IDataScopePort.DataScopeResult.SelfOnly) {
            return selfOrgId > 0 ? Set.of(selfOrgId) : Set.of();
        }
        return ((IDataScopePort.DataScopeResult.Orgs) scope).orgIds();
    }
}
