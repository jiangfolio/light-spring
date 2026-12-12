package io.github.jiangbyte.light.system.modular.org.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.audit.AuditSummary;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.page.PageQuery;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.IdResp;
import io.github.jiangbyte.light.common.response.IdsReq;
import io.github.jiangbyte.light.common.util.IdUtil;
import io.github.jiangbyte.light.system.core.support.DataScopeSupport;
import io.github.jiangbyte.light.system.modular.org.convert.OrgConvert;
import io.github.jiangbyte.light.system.modular.org.dto.OrgCreateReq;
import io.github.jiangbyte.light.system.modular.org.dto.OrgDetailQuery;
import io.github.jiangbyte.light.system.modular.org.dto.OrgItem;
import io.github.jiangbyte.light.system.modular.org.dto.OrgNode;
import io.github.jiangbyte.light.system.modular.org.dto.OrgPageQuery;
import io.github.jiangbyte.light.system.modular.org.dto.OrgTreeQuery;
import io.github.jiangbyte.light.system.modular.org.dto.OrgUpdateReq;
import io.github.jiangbyte.light.system.modular.org.entity.SysOrg;
import io.github.jiangbyte.light.system.modular.org.mapper.SysOrgMapper;
import io.github.jiangbyte.light.system.modular.user.entity.SysUser;
import io.github.jiangbyte.light.system.modular.user.mapper.SysUserMapper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 组织管理：分页 / 树 / 详情 / 增改删。
 */
@Service
@RequiredArgsConstructor
public class OrgService {

    private final SysOrgMapper orgMapper;
    private final SysUserMapper userMapper;
    private final DataScopeSupport dataScopeSupport;
    private final OrgConvert orgConvert;

    /**
     * 创建组织：父级与编码唯一性校验。
     */
    public IdResp create(OrgCreateReq req) {
        // 1. 校验编码唯一
        assertCodeFree(req.getCode(), null);
        // 2. 校验父组织存在（0 为根）
        long parentId = IdUtil.toLong(req.getParentId(), "parent_id", 0);
        if (parentId > 0 && orgMapper.selectById(parentId) == null) {
            throw BizException.badRequest("上级组织不存在");
        }
        // 2.1 数据范围：父组织须可见；根组织仅全局可建（对齐 gozero AllowOrg）
        long operatorId = CurrentUser.userId();
        DataScopeSupport.DataScopeResult scope = dataScopeSupport.resolve(operatorId);
        long selfOrgId = operatorOrgId(operatorId);
        if (parentId > 0) {
            dataScopeSupport.assertAllowOrg(scope, selfOrgId, parentId);
        } else if (!(scope instanceof DataScopeSupport.DataScopeResult.All)) {
            throw BizException.forbidden("无数据权限");
        }
        // 3. 落库
        long operator = operatorId;
        SysOrg org = new SysOrg();
        org.setParentId(parentId);
        org.setName(req.getName().trim());
        org.setCode(req.getCode().trim());
        org.setSort(IdUtil.toInt(req.getSort(), "sort", 0));
        org.setStatus(IdUtil.toInt(req.getStatus(), "status", 1));
        org.setCreatedBy(operator);
        org.setUpdatedBy(operator);
        orgMapper.insert(org);
        AuditSummary.set("创建组织「" + org.getName() + "」");
        return IdResp.of(org.getId());
    }

    /**
     * 删除组织：存在子节点或仍有用户时拒绝。
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(IdsReq req) {
        // 1. 解析并去重 ID，空列表直接返回
        List<Long> ids = IdUtil.parseIds(req.getIds(), 1000);
        if (ids.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        // 2. 全量校验存在性（分批拉取，逐批校验）
        List<SysOrg> orgs = listByIds(ids);
        if (orgs.size() != ids.size()) {
            throw BizException.of(404, "组织不存在");
        }
        // 2.1 数据范围：目标组织须全部可见（对齐 gozero AllowOrg）
        long operatorId = CurrentUser.userId();
        DataScopeSupport.DataScopeResult scope = dataScopeSupport.resolve(operatorId);
        long selfOrgId = operatorOrgId(operatorId);
        for (SysOrg org : orgs) {
            dataScopeSupport.assertAllowOrg(scope, selfOrgId, org.getId());
        }
        // 3. 存在子节点则拒绝
        Long children =
                orgMapper.selectCount(new LambdaQueryWrapper<SysOrg>().in(SysOrg::getParentId, ids));
        if (children != null && children > 0) {
            throw BizException.badRequest("组织存在子节点，无法删除");
        }
        // 4. 仍有用户挂载则拒绝
        Long users =
                userMapper.selectCount(new LambdaQueryWrapper<SysUser>().in(SysUser::getOrgId, ids));
        if (users != null && users > 0) {
            throw BizException.badRequest("组织下仍有用户，无法删除");
        }
        // 5. 分批物理删除
        for (int i = 0; i < ids.size(); i += 500) {
            orgMapper.deleteByIds(ids.subList(i, Math.min(i + 500, ids.size())));
        }
        AuditSummary.set("删除组织 " + ids.size() + " 个");
    }

    /**
     * 组织详情。
     */
    public OrgItem detail(OrgDetailQuery query) {
        long id = IdUtil.requireLong(query.getId(), "id");
        SysOrg org = orgMapper.selectById(id);
        if (org == null) {
            throw BizException.of(404, "组织不存在");
        }
        // 数据范围：目标组织须可见（对齐 gozero AllowOrg）
        long operatorId = CurrentUser.userId();
        dataScopeSupport.assertAllowOrg(
                dataScopeSupport.resolve(operatorId), operatorOrgId(operatorId), id);
        return orgConvert.toItem(org);
    }

    /**
     * 组织分页列表。
     */
    public PageResult<OrgItem> page(OrgPageQuery query) {
        // 1. 解析分页参数
        var page = PageQuery.of(query.getPage(), query.getPage_size());
        // 2. 数据范围过滤：范围为空直接返回空页（对齐 gozero ForOrgPage）
        long operatorId = CurrentUser.userId();
        LambdaQueryWrapper<SysOrg> wrapper = new LambdaQueryWrapper<>();
        if (!applyOrgScope(wrapper, dataScopeSupport.resolve(operatorId), operatorOrgId(operatorId))) {
            return PageResult.of(List.of(), page.page(), page.pageSize(), 0);
        }
        // 3. 组装过滤条件
        wrapper
                .like(StrUtil.isNotBlank(query.getName()), SysOrg::getName, query.getName())
                .eq(StrUtil.isNotBlank(query.getCode()), SysOrg::getCode, query.getCode())
                .eq(
                        StrUtil.isNotBlank(query.getStatus()),
                        SysOrg::getStatus,
                        IdUtil.toInt(query.getStatus(), "status", 1))
                .orderByAsc(SysOrg::getSort)
                .orderByDesc(SysOrg::getCreatedAt);
        Page<SysOrg> result = orgMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(orgConvert::toItem).toList(),
                page.page(),
                page.pageSize(),
                result.getTotal());
    }

    /**
     * 组织树形列表。
     */
    public List<OrgNode> tree(OrgTreeQuery query) {
        // 1. 数据范围过滤：范围为空直接返回空树（对齐 gozero ForOrgPage）
        long operatorId = CurrentUser.userId();
        LambdaQueryWrapper<SysOrg> wrapper = new LambdaQueryWrapper<>();
        if (!applyOrgScope(wrapper, dataScopeSupport.resolve(operatorId), operatorOrgId(operatorId))) {
            return List.of();
        }
        // 2. 一次性拉取过滤后的全量组织（组织规模天然有界）
        wrapper
                .like(StrUtil.isNotBlank(query.getName()), SysOrg::getName, query.getName())
                .eq(StrUtil.isNotBlank(query.getCode()), SysOrg::getCode, query.getCode())
                .eq(
                        StrUtil.isNotBlank(query.getStatus()),
                        SysOrg::getStatus,
                        IdUtil.toInt(query.getStatus(), "status", 1))
                .orderByAsc(SysOrg::getSort)
                .orderByDesc(SysOrg::getCreatedAt);
        List<SysOrg> orgs = orgMapper.selectList(wrapper);
        // 2. 按父 ID 分组；流已按 sort 排序，组内顺序天然有序
        Map<Long, List<SysOrg>> byParent =
                orgs.stream()
                        .collect(
                                Collectors.groupingBy(
                                        SysOrg::getParentId, LinkedHashMap::new, Collectors.toList()));
        // 3. 从根（0 或父不在结果集内）递归组装，顺序沿用查询排序
        Set<Long> present = orgs.stream().map(SysOrg::getId).collect(Collectors.toSet());
        List<OrgNode> roots = new ArrayList<>();
        for (SysOrg org : orgs) {
            if (org.getParentId() == 0 || !present.contains(org.getParentId())) {
                roots.add(toNode(org, byParent));
            }
        }
        return roots;
    }

    /**
     * 更新组织：仅更新传入字段；不允许把父级改为自身或后代；非全局禁止摘根。
     */
    public void update(OrgUpdateReq req) {
        // 1. 存在性校验
        long id = IdUtil.requireLong(req.getId(), "id");
        SysOrg exist = orgMapper.selectById(id);
        if (exist == null) {
            throw BizException.of(404, "组织不存在");
        }
        // 2. 数据范围：目标组织须可见
        long operatorId = CurrentUser.userId();
        DataScopeSupport.DataScopeResult scope = dataScopeSupport.resolve(operatorId);
        long selfOrgId = 0;
        SysUser opUser = userMapper.selectById(operatorId);
        if (opUser != null && opUser.getOrgId() != null) {
            selfOrgId = opUser.getOrgId();
        }
        dataScopeSupport.assertAllowOrg(scope, selfOrgId, id);
        // 3. 编码唯一性校验
        if (StrUtil.isNotBlank(req.getCode())) {
            assertCodeFree(req.getCode(), id);
        }
        // 4. 父级调整：不能为自身；非全局禁止摘根；新父须在范围内且不成环
        if (StrUtil.isNotBlank(req.getParentId())) {
            long parentId = IdUtil.toLong(req.getParentId(), "parent_id", 0);
            if (parentId == id) {
                throw BizException.badRequest("父组织不能是自身");
            }
            if (parentId == 0) {
                if (!(scope instanceof DataScopeSupport.DataScopeResult.All)) {
                    throw BizException.forbidden("无数据权限");
                }
            } else {
                dataScopeSupport.assertAllowOrg(scope, selfOrgId, parentId);
                Set<Long> descendants = collectDescendants(id);
                if (descendants.contains(parentId)) {
                    throw BizException.badRequest("父组织不能是自身的子节点");
                }
                if (orgMapper.selectById(parentId) == null) {
                    throw BizException.badRequest("上级组织不存在");
                }
            }
        }
        // 5. 按需更新
        SysOrg patch = new SysOrg();
        patch.setId(id);
        patch.setParentId(
                StrUtil.isBlank(req.getParentId())
                        ? null
                        : IdUtil.toLong(req.getParentId(), "parent_id", 0));
        patch.setName(StrUtil.blankToDefault(req.getName(), null));
        patch.setCode(StrUtil.blankToDefault(req.getCode(), null));
        patch.setSort(StrUtil.isBlank(req.getSort()) ? null : IdUtil.toInt(req.getSort(), "sort", 0));
        patch.setStatus(
                StrUtil.isBlank(req.getStatus()) ? null : IdUtil.toInt(req.getStatus(), "status", 1));
        patch.setUpdatedBy(operatorId);
        orgMapper.updateById(patch);
        AuditSummary.set("更新组织「" + StrUtil.blankToDefault(req.getName(), exist.getName()) + "」");
    }

    /**
     * 校验编码未被其他组织占用。
     */
    private void assertCodeFree(String code, Long selfId) {
        if (StrUtil.isBlank(code)) {
            return;
        }
        SysOrg exist =
                orgMapper.selectOne(new LambdaQueryWrapper<SysOrg>().eq(SysOrg::getCode, code.trim()));
        if (exist != null && (selfId == null || !exist.getId().equals(selfId))) {
            throw BizException.badRequest("组织编码已存在");
        }
    }

    /**
     * 收集某组织的全部后代 ID（逐层展开，组织树深度有限）。
     */
    private Set<Long> collectDescendants(long rootId) {
        Set<Long> result = new java.util.HashSet<>();
        List<Long> frontier = List.of(rootId);
        while (!frontier.isEmpty()) {
            List<SysOrg> children =
                    orgMapper.selectList(
                            new LambdaQueryWrapper<SysOrg>()
                                    .select(SysOrg::getId)
                                    .in(SysOrg::getParentId, frontier));
            frontier = children.stream().map(SysOrg::getId).filter(result::add).toList();
        }
        return result;
    }

    /**
     * 操作者组织 ID（0 表示无组织）。
     */
    private long operatorOrgId(long operatorId) {
        SysUser user = userMapper.selectById(operatorId);
        return user == null || user.getOrgId() == null ? 0 : user.getOrgId();
    }

    /**
     * 追加组织数据范围过滤；返回 false 表示范围为空（无可见组织）。
     */
    private boolean applyOrgScope(
            LambdaQueryWrapper<SysOrg> wrapper, DataScopeSupport.DataScopeResult scope, long selfOrgId) {
        if (scope instanceof DataScopeSupport.DataScopeResult.All) {
            return true;
        }
        if (scope instanceof DataScopeSupport.DataScopeResult.SelfOnly) {
            if (selfOrgId <= 0) {
                return false;
            }
            wrapper.eq(SysOrg::getId, selfOrgId);
            return true;
        }
        Set<Long> orgIds = ((DataScopeSupport.DataScopeResult.Orgs) scope).orgIds();
        if (orgIds.isEmpty()) {
            return false;
        }
        wrapper.in(SysOrg::getId, orgIds);
        return true;
    }

    private List<SysOrg> listByIds(List<Long> ids) {
        List<SysOrg> result = new ArrayList<>();
        // 1. 500 一批拉取，避免超长 IN
        for (int i = 0; i < ids.size(); i += 500) {
            result.addAll(orgMapper.selectByIds(ids.subList(i, Math.min(i + 500, ids.size()))));
        }
        return result;
    }

    private OrgNode toNode(SysOrg org, Map<Long, List<SysOrg>> byParent) {
        // 1. 扁平字段交给 MapStruct
        OrgNode node = orgConvert.toNode(org);
        // 2. 子节点递归组装（父缺失的保留在根，不静默丢弃）；分组保留查询顺序
        List<OrgNode> children = new ArrayList<>();
        for (SysOrg child : byParent.getOrDefault(org.getId(), List.of())) {
            children.add(toNode(child, byParent));
        }
        node.setChildren(children);
        return node;
    }
}
