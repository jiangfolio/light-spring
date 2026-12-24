package io.github.jiangbyte.light.system.modular.org.service;

import io.github.jiangbyte.light.common.core.response.IdParam;

import java.util.Objects;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.core.audit.AuditSummary;
import io.github.jiangbyte.light.common.core.CurrentUser;
import io.github.jiangbyte.light.common.core.exception.BizException;
import io.github.jiangbyte.light.common.core.util.SafeIn;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.core.response.IdsParam;
import io.github.jiangbyte.light.system.core.support.DataScopeSupport;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.tree.TreeUtil;
import io.github.jiangbyte.light.system.modular.org.param.OrgCreateParam;
import io.github.jiangbyte.light.system.modular.org.result.OrgResult;
import io.github.jiangbyte.light.system.modular.org.result.OrgNodeResult;
import io.github.jiangbyte.light.system.modular.org.param.OrgPageParam;
import io.github.jiangbyte.light.system.modular.org.param.OrgTreeParam;
import io.github.jiangbyte.light.system.modular.org.param.OrgUpdateParam;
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

    /**
     * 创建组织：父级与编码唯一性校验。
     */
    public void create(OrgCreateParam req) {
        // 1. 校验编码唯一
        assertCodeFree(req.getCode(), null);
        // 2. 校验父组织存在（0 为根）
        long parentId = (req.getParentId() == null ? 0L : req.getParentId());
        if (parentId > 0 && orgMapper.selectById(parentId) == null) {
            throw BizException.badRequest("上级组织不存在");
        }
        // 2.1 数据范围：父组织须可见；根组织仅全局可建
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
        org.setSort((req.getSort() == null ? 0 : req.getSort()));
        org.setStatus((req.getStatus() == null ? 1 : req.getStatus()));
        org.setCreatedBy(operator);
        org.setUpdatedBy(operator);
        orgMapper.insert(org);
        AuditSummary.set("创建组织「" + org.getName() + "」");
    }

    /**
     * 删除组织：存在子节点或仍有用户时拒绝。
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(IdsParam req) {
        // 1. 解析并去重 ID，空列表直接返回
        List<Long> ids = req.getIds();
        if (ids.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        // 2. 全量校验存在性（分批拉取，逐批校验）
        List<SysOrg> orgs = listByIds(ids);
        if (orgs.size() != ids.size()) {
            throw BizException.of(404, "组织不存在");
        }
        // 2.1 数据范围：目标组织须全部可见
        long operatorId = CurrentUser.userId();
        DataScopeSupport.DataScopeResult scope = dataScopeSupport.resolve(operatorId);
        long selfOrgId = operatorOrgId(operatorId);
        for (SysOrg org : orgs) {
            dataScopeSupport.assertAllowOrg(scope, selfOrgId, org.getId());
        }
        // 3. 存在子节点则拒绝
        long children =
                SafeIn.count(
                        ids,
                        chunk -> {
                            Long n =
                                    orgMapper.selectCount(
                                            new LambdaQueryWrapper<SysOrg>().in(SysOrg::getParentId, chunk));
                            return n == null ? 0L : n;
                        });
        if (children > 0) {
            throw BizException.badRequest("组织存在子节点，无法删除");
        }
        // 4. 仍有用户挂载则拒绝
        long users =
                SafeIn.count(
                        ids,
                        chunk -> {
                            Long n =
                                    userMapper.selectCount(
                                            new LambdaQueryWrapper<SysUser>().in(SysUser::getOrgId, chunk));
                            return n == null ? 0L : n;
                        });
        if (users > 0) {
            throw BizException.badRequest("组织下仍有用户，无法删除");
        }
        // 5. 分批物理删除
        SafeIn.forEach(ids, orgMapper::deleteByIds);
        AuditSummary.set("删除组织 " + ids.size() + " 个");
    }

    /**
     * 组织详情。
     */
    public OrgResult detail(IdParam query) {
        long id = query.getId();
        SysOrg org = orgMapper.selectById(id);
        if (org == null) {
            throw BizException.of(404, "组织不存在");
        }
        // 数据范围：目标组织须可见
        long operatorId = CurrentUser.userId();
        dataScopeSupport.assertAllowOrg(
                dataScopeSupport.resolve(operatorId), operatorOrgId(operatorId), id);
        return BeanUtil.toBean(org, OrgResult.class);
    }

    /**
     * 组织分页列表。
     */
    public Page<OrgResult> page(Page<?> page, OrgPageParam query) {
        // 1. 解析分页参数
        // 2. 数据范围过滤：范围为空直接返回空页
        long operatorId = CurrentUser.userId();
        LambdaQueryWrapper<SysOrg> wrapper = new LambdaQueryWrapper<>();
        if (!applyOrgScope(wrapper, dataScopeSupport.resolve(operatorId), operatorOrgId(operatorId))) {
            return new Page<>(page.getCurrent(), page.getSize(), 0);
        }
        // 3. 组装过滤条件
        wrapper
                .like(StrUtil.isNotBlank(query.getName()), SysOrg::getName, query.getName())
                .eq(StrUtil.isNotBlank(query.getCode()), SysOrg::getCode, query.getCode())
                .eq(
                        query.getStatus() != null,
                        SysOrg::getStatus,
                        (query.getStatus() == null ? 1 : query.getStatus()))
                .orderByAsc(SysOrg::getSort)
                .orderByDesc(SysOrg::getCreatedAt);
        Page<SysOrg> result = orgMapper.selectPage(new Page<>(page.getCurrent(), page.getSize()), wrapper);
        Page<OrgResult> target = BeanUtil.toBean(result, Page.class);
        target.setRecords(
                result.getRecords().stream()
                        .map(item -> BeanUtil.toBean(item, OrgResult.class))
                        .toList());
        return target;
    }

    /**
     * 组织树形列表。
     */
    public List<OrgNodeResult> tree(OrgTreeParam query) {
        // 1. 数据范围过滤：范围为空直接返回空树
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
                        query.getStatus() != null,
                        SysOrg::getStatus,
                        (query.getStatus() == null ? 1 : query.getStatus()))
                .orderByAsc(SysOrg::getSort)
                .orderByDesc(SysOrg::getCreatedAt);
        List<SysOrg> orgs = orgMapper.selectList(wrapper);
        // 2. 从根（0 或父不在结果集内）组装，顺序沿用查询排序
        Set<Long> present = orgs.stream().map(SysOrg::getId).collect(Collectors.toSet());
        List<OrgNodeResult> nodes =
                orgs.stream()
                        .map(
                                org -> {
                                    OrgNodeResult node =
                                            BeanUtil.toBean(org, OrgNodeResult.class);
                                    if (org.getParentId() != 0
                                            && !present.contains(org.getParentId())) {
                                        node.setParentId(0L);
                                    }
                                    return node;
                                })
                        .toList();
        return TreeUtil.build(
                nodes,
                0L,
                OrgNodeResult::getId,
                OrgNodeResult::getParentId,
                OrgNodeResult::setChildren);
    }

    /**
     * 更新组织：仅更新传入字段；不允许把父级改为自身或后代；非全局禁止摘根。
     */
    public void update(OrgUpdateParam req) {
        // 1. 存在性校验
        long id = req.getId();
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
        if (req.getParentId() != null) {
            long parentId = (req.getParentId() == null ? 0L : req.getParentId());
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
                req.getParentId() == null
                        ? null
                        : (req.getParentId() == null ? 0L : req.getParentId()));
        patch.setName(StrUtil.blankToDefault(req.getName(), null));
        patch.setCode(StrUtil.blankToDefault(req.getCode(), null));
        patch.setSort(req.getSort() == null ? null : (req.getSort() == null ? 0 : req.getSort()));
        patch.setStatus(
                req.getStatus() == null ? null : (req.getStatus() == null ? 1 : req.getStatus()));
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
            List<Long> next = new ArrayList<>();
            SafeIn.query(
                            frontier,
                            chunk ->
                                    orgMapper.selectList(
                                            new LambdaQueryWrapper<SysOrg>()
                                                    .select(SysOrg::getId)
                                                    .in(SysOrg::getParentId, chunk)))
                    .forEach(
                            row -> {
                                if (result.add(row.getId())) {
                                    next.add(row.getId());
                                }
                            });
            frontier = next;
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
        SafeIn.apply(wrapper, SysOrg::getId, orgIds);
        return true;
    }

    private List<SysOrg> listByIds(List<Long> ids) {
        // 1. SafeIn 分批拉取，避免超长 IN
        return SafeIn.query(ids, orgMapper::selectByIds);
    }

}
