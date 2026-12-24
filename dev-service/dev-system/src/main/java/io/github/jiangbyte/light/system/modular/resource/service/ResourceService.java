package io.github.jiangbyte.light.system.modular.resource.service;

import io.github.jiangbyte.light.common.core.response.IdParam;

import java.util.Objects;
import java.util.regex.Pattern;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.lang.tree.TreeUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.core.CurrentUser;
import io.github.jiangbyte.light.common.core.exception.BizException;
import io.github.jiangbyte.light.common.core.util.SafeIn;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.core.response.IdsParam;
import io.github.jiangbyte.light.system.core.support.ProtectSupport;
import io.github.jiangbyte.light.system.core.support.RbacCache;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.modular.resource.param.ResourceCreateParam;
import io.github.jiangbyte.light.system.modular.resource.result.ResourceResult;
import io.github.jiangbyte.light.system.modular.resource.param.ResourceListParam;
import io.github.jiangbyte.light.system.modular.resource.result.ResourceNodeResult;
import io.github.jiangbyte.light.system.modular.resource.param.ResourcePageParam;
import io.github.jiangbyte.light.system.modular.resource.param.ResourceTreeParam;
import io.github.jiangbyte.light.system.modular.resource.param.ResourceUpdateParam;
import io.github.jiangbyte.light.system.modular.resource.entity.SysResource;
import io.github.jiangbyte.light.system.modular.resource.mapper.SysResourceMapper;
import io.github.jiangbyte.light.system.modular.role.entity.RelRoleResource;
import io.github.jiangbyte.light.system.modular.role.mapper.RelRoleResourceMapper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.github.jiangbyte.light.system.modular.resource.enums.ResourceType;

/**
 * 资源管理：目录 / 菜单 / 按钮的增删改查、列表与树。
 */
@Service
@RequiredArgsConstructor
public class ResourceService {

    /** 权限码格式：三段小写，段内多单词用 _。 */
    private static final Pattern PERM_CODE_PATTERN =
            Pattern.compile("^[a-z]+(_[a-z]+)*:[a-z]+(_[a-z]+)*:[a-z]+(_[a-z]+)*$");

    private final SysResourceMapper resourceMapper;
    private final RelRoleResourceMapper roleResourceMapper;
    private final ProtectSupport protectSupport;
    private final RbacCache rbacCache;

    /**
     * 创建资源：类型枚举、父级与权限码唯一性校验。
     */
    public void create(ResourceCreateParam req) {
        // 1. 校验类型；按钮必须带权限码
        String type = req.getType().trim();
        assertType(type);
        if (ResourceType.BUTTON.matches(type) && StrUtil.isBlank(req.getPermCode())) {
            throw BizException.badRequest("按钮资源必须指定权限码");
        }
        // 2. 校验父资源存在（0 为根）
        long parentId = (req.getParentId() == null ? 0L : req.getParentId());
        if (parentId > 0 && resourceMapper.selectById(parentId) == null) {
            throw BizException.badRequest("父资源不存在");
        }
        // 3. 校验权限码唯一（空码不校验，DB 允许多 NULL）
        assertPermCodeFree(req.getPermCode(), null);
        // 3.1 非超管只能写入自己已持有的权限码
        long operator = CurrentUser.userId();
        protectSupport.assertCanSetPermCode(operator, req.getPermCode());
        // 4. 落库
        SysResource res = new SysResource();
        res.setParentId(parentId);
        res.setName(req.getName().trim());
        res.setType(type);
        res.setPermCode(StrUtil.blankToDefault(req.getPermCode(), null));
        res.setPath(StrUtil.blankToDefault(req.getPath(), ""));
        res.setComponentPath(StrUtil.blankToDefault(req.getComponentPath(), ""));
        res.setRedirect(StrUtil.blankToDefault(req.getRedirect(), ""));
        res.setRouteName(StrUtil.blankToDefault(req.getRouteName(), ""));
        res.setIcon(StrUtil.blankToDefault(req.getIcon(), ""));
        res.setHidden(req.getHidden() == null ? 0 : req.getHidden());
        res.setKeepAlive(req.getKeepAlive() == null ? 0 : req.getKeepAlive());
        res.setAffix(req.getAffix() == null ? 0 : req.getAffix());
        res.setSort((req.getSort() == null ? 0 : req.getSort()));
        res.setStatus((req.getStatus() == null ? 1 : req.getStatus()));
        res.setCreatedBy(operator);
        res.setUpdatedBy(operator);
        resourceMapper.insert(res);
    }

    /**
     * 删除资源：存在子节点则拒绝；级联清理角色绑定。
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(IdsParam req) {
        // 1. 解析并校验存在性
        List<Long> ids = req.getIds();
        if (ids.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        List<SysResource> resources = SafeIn.query(ids, resourceMapper::selectByIds);
        if (resources.size() != ids.size()) {
            throw BizException.badRequest("资源不存在");
        }
        // 1.1 非超管只能删改自己角色资源树内的资源
        protectSupport.assertCanMutateResources(CurrentUser.userId(), ids);
        // 2. 存在子节点则拒绝
        long children =
                SafeIn.count(
                        ids,
                        chunk -> {
                            Long n =
                                    resourceMapper.selectCount(
                                            new LambdaQueryWrapper<SysResource>()
                                                    .in(SysResource::getParentId, chunk));
                            return n == null ? 0L : n;
                        });
        if (children > 0) {
            throw BizException.badRequest("资源存在子节点，无法删除");
        }
        // 3. 级联清理角色绑定后删除资源；删除前失效受影响用户的 RBAC 缓存
        for (Long rid : ids) {
            rbacCache.invalidateUsersOfResource(rid);
        }
        SafeIn.forEach(
                ids,
                chunk -> {
                    roleResourceMapper.delete(
                            new LambdaQueryWrapper<RelRoleResource>()
                                    .in(RelRoleResource::getResourceId, chunk));
                    resourceMapper.deleteByIds(chunk);
                });
    }

    /**
     * 资源详情。
     */
    public ResourceResult detail(IdParam query) {
        // 1. 取资源
        long id = query.getId();
        SysResource res = resourceMapper.selectById(id);
        if (res == null) {
            throw BizException.badRequest("资源不存在");
        }
        ResourceResult item = BeanUtil.toBean(res, ResourceResult.class);
        item.setPermCode(StrUtil.blankToDefault(res.getPermCode(), ""));
        return item;
    }

    /**
     * 资源列表（业务有界：全量资源规模可控）。
     */
    public List<ResourceResult> list(ResourceListParam query) {
        // 1. 组装过滤条件
        LambdaQueryWrapper<SysResource> wrapper =
                new LambdaQueryWrapper<SysResource>()
                        .eq(
                                query.getParentId() != null,
                                SysResource::getParentId,
                                (query.getParentId() == null ? 0L : query.getParentId()))
                        .eq(query.getType() != null, SysResource::getType, query.getType())
                        .like(StrUtil.isNotBlank(query.getName()), SysResource::getName, query.getName())
                        .eq(
                                query.getStatus() != null,
                                SysResource::getStatus,
                                (query.getStatus() == null ? 1 : query.getStatus()))
                        .orderByAsc(SysResource::getSort)
                        .orderByAsc(SysResource::getId);
        return resourceMapper.selectList(wrapper).stream()
                .map(
                        resource -> {
                            ResourceResult item =
                                    BeanUtil.toBean(resource, ResourceResult.class);
                            item.setPermCode(
                                    StrUtil.blankToDefault(resource.getPermCode(), ""));
                            return item;
                        })
                .toList();
    }

    /**
     * 资源分页列表。
     */
    public Page<ResourceResult> page(Page<?> page, ResourcePageParam query) {
        // 1. 解析分页参数
        // 2. 组装过滤条件
        LambdaQueryWrapper<SysResource> wrapper =
                new LambdaQueryWrapper<SysResource>()
                        .like(StrUtil.isNotBlank(query.getName()), SysResource::getName, query.getName())
                        .eq(query.getType() != null, SysResource::getType, query.getType())
                        .eq(
                                query.getParentId() != null,
                                SysResource::getParentId,
                                (query.getParentId() == null ? 0L : query.getParentId()))
                        .eq(
                                query.getStatus() != null,
                                SysResource::getStatus,
                                (query.getStatus() == null ? 1 : query.getStatus()))
                        .orderByAsc(SysResource::getSort)
                        .orderByAsc(SysResource::getId);
        Page<SysResource> result =
                resourceMapper.selectPage(new Page<>(page.getCurrent(), page.getSize()), wrapper);
        Page<ResourceResult> target = BeanUtil.toBean(result, Page.class);
        target.setRecords(
                result.getRecords().stream()
                        .map(
                                resource -> {
                                    ResourceResult item =
                                            BeanUtil.toBean(resource, ResourceResult.class);
                                    item.setPermCode(
                                            StrUtil.blankToDefault(resource.getPermCode(), ""));
                                    return item;
                                })
                        .toList());
        return target;
    }

    /**
     * 资源树形列表。
     */
    public List<ResourceNodeResult> tree(ResourceTreeParam query) {
        // 1. 一次性拉取过滤后的目录/菜单/按钮，授权页不再按菜单拆请求
        String type = StrUtil.trim(query.getType());
        LambdaQueryWrapper<SysResource> wrapper =
                new LambdaQueryWrapper<SysResource>()
                        .like(StrUtil.isNotBlank(query.getName()), SysResource::getName, query.getName())
                        .eq(StrUtil.isNotBlank(type), SysResource::getType, type)
                        .eq(
                                query.getStatus() != null,
                                SysResource::getStatus,
                                (query.getStatus() == null ? 1 : query.getStatus()))
                        .orderByAsc(SysResource::getSort)
                        .orderByAsc(SysResource::getId);
        if (StrUtil.isBlank(type)) {
            SafeIn.apply(wrapper, SysResource::getType, ResourceType.codes());
        }
        List<SysResource> resources = resourceMapper.selectList(wrapper);
        // 2. 父缺失的节点保留为根，不静默丢资源
        Set<Long> present = resources.stream().map(SysResource::getId).collect(Collectors.toSet());
        List<ResourceNodeResult> nodes =
                resources.stream()
                        .map(
                                resource -> {
                                    ResourceNodeResult node =
                                            BeanUtil.toBean(resource, ResourceNodeResult.class);
                                    node.setPermCode(
                                            StrUtil.blankToDefault(resource.getPermCode(), ""));
                                    if (resource.getParentId() != 0
                                            && !present.contains(resource.getParentId())) {
                                        node.setParentId(0L);
                                    }
                                    return node;
                                })
                        .toList();
        return TreeUtil.build(
                nodes,
                0L,
                ResourceNodeResult::getId,
                ResourceNodeResult::getParentId,
                ResourceNodeResult::setChildren);
    }

    /**
     * 更新资源：类型 / 权限码唯一性、父级不能为自身或后代。
     */
    public void update(ResourceUpdateParam req) {
        // 1. 存在性校验
        long id = req.getId();
        SysResource exist = resourceMapper.selectById(id);
        if (exist == null) {
            throw BizException.badRequest("资源不存在");
        }
        // 2. 类型与权限码校验
        if (req.getType() != null) {
            assertType(req.getType().trim());
        }
        if (StrUtil.isNotBlank(req.getPermCode())) {
            assertPermCodeFree(req.getPermCode(), id);
        }
        // 2.0 更新后若为按钮，必须有权限码
        String finalType = req.getType() != null ? req.getType().trim() : exist.getType();
        String finalPerm =
                StrUtil.isNotBlank(req.getPermCode()) ? req.getPermCode().trim() : exist.getPermCode();
        if (ResourceType.BUTTON.matches(finalType) && StrUtil.isBlank(finalPerm)) {
            throw BizException.badRequest("按钮资源必须指定权限码");
        }
        // 2.1 非超管只能删改自有资源、只能写入自己已持有的权限码
        long operator = CurrentUser.userId();
        protectSupport.assertCanMutateResources(operator, List.of(id));
        protectSupport.assertCanSetPermCode(operator, req.getPermCode());
        // 3. 父级调整：不能为自身，且不能落入自己的子树
        if (req.getParentId() != null) {
            long parentId = (req.getParentId() == null ? 0L : req.getParentId());
            if (parentId == id) {
                throw BizException.badRequest("父资源不能是自身");
            }
            if (parentId > 0) {
                Set<Long> descendants = collectDescendants(id);
                if (descendants.contains(parentId)) {
                    throw BizException.badRequest("父资源不能是自身的子节点");
                }
                if (resourceMapper.selectById(parentId) == null) {
                    throw BizException.badRequest("父资源不存在");
                }
            }
        }
        // 4. 按需更新
        SysResource patch = new SysResource();
        patch.setId(id);
        patch.setParentId(
                req.getParentId() == null
                        ? null
                        : (req.getParentId() == null ? 0L : req.getParentId()));
        patch.setName(StrUtil.blankToDefault(req.getName(), null));
        patch.setType(StrUtil.blankToDefault(req.getType(), null));
        patch.setPermCode(StrUtil.isBlank(req.getPermCode()) ? null : req.getPermCode().trim());
        patch.setPath(StrUtil.blankToDefault(req.getPath(), null));
        patch.setComponentPath(StrUtil.blankToDefault(req.getComponentPath(), null));
        patch.setRedirect(StrUtil.blankToDefault(req.getRedirect(), null));
        patch.setRouteName(StrUtil.blankToDefault(req.getRouteName(), null));
        patch.setIcon(StrUtil.blankToDefault(req.getIcon(), null));
        patch.setHidden(req.getHidden());
        patch.setKeepAlive(req.getKeepAlive());
        patch.setAffix(req.getAffix());
        patch.setSort(req.getSort() == null ? null : (req.getSort() == null ? 0 : req.getSort()));
        patch.setStatus(
                req.getStatus() == null ? null : (req.getStatus() == null ? 1 : req.getStatus()));
        patch.setUpdatedBy(CurrentUser.userId());
        resourceMapper.updateById(patch);
        // 资源权限码变更后失效绑定角色持有的用户缓存
        rbacCache.invalidateUsersOfResource(id);
    }

    private void assertType(String type) {
        if (ResourceType.of(type) == null) {
            throw BizException.badRequest("资源类型仅支持 directory/menu/button");
        }
    }

    /**
     * 权限码格式 + 唯一校验（空白跳过）。
     */
    private void assertPermCodeFree(String permCode, Long selfId) {
        if (StrUtil.isBlank(permCode)) {
            return;
        }
        String code = permCode.trim();
        // 1. 三段式格式：{模块}:{资源}:{动作}，段内多单词用 _
        if (!validPermCode(code)) {
            throw BizException.badRequest("权限码格式须为 module:resource:action");
        }
        // 2. 全局唯一（排除自身）
        SysResource exist =
                resourceMapper.selectOne(
                        new LambdaQueryWrapper<SysResource>().eq(SysResource::getPermCode, code));
        if (exist != null && (selfId == null || !exist.getId().equals(selfId))) {
            throw BizException.badRequest("权限码已存在");
        }
    }

    /**
     * 收集全部后代 ID（资源树深度有限）。
     */
    private Set<Long> collectDescendants(long rootId) {
        Set<Long> result = new java.util.HashSet<>();
        List<Long> frontier = List.of(rootId);
        while (!frontier.isEmpty()) {
            List<Long> next = new ArrayList<>();
            SafeIn.query(
                            frontier,
                            chunk ->
                                    resourceMapper.selectList(
                                            new LambdaQueryWrapper<SysResource>()
                                                    .select(SysResource::getId)
                                                    .in(SysResource::getParentId, chunk)))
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
     * 校验权限码是否符合三段式格式。
     */
    private static boolean validPermCode(String code) {
        return code != null && PERM_CODE_PATTERN.matcher(code.trim()).matches();
    }

}
