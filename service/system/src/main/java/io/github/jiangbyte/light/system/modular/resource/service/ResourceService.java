package io.github.jiangbyte.light.system.modular.resource.service;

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
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.core.support.ProtectSupport;
import io.github.jiangbyte.light.system.core.support.RbacCache;
import io.github.jiangbyte.light.system.modular.resource.convert.ResourceConvert;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourceCreateReq;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourceDetailQuery;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourceItem;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourceListQuery;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourceNode;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourcePageQuery;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourceTreeQuery;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourceUpdateReq;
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

/**
 * 资源管理：目录 / 菜单 / 按钮的增删改查、列表与树。
 */
@Service
@RequiredArgsConstructor
public class ResourceService {

    private static final List<String> TYPES = List.of("directory", "menu", "button");
    private static final List<String> TREE_TYPES = List.of("directory", "menu");

    private final SysResourceMapper resourceMapper;
    private final RelRoleResourceMapper roleResourceMapper;
    private final ResourceConvert resourceConvert;
    private final ProtectSupport protectSupport;
    private final RbacCache rbacCache;

    /**
     * 创建资源：类型枚举、父级与权限码唯一性校验。
     */
    public IdResp create(ResourceCreateReq req) {
        // 1. 校验类型；按钮必须带权限码（对齐 gozero resource_create 校验）
        String type = req.getType().trim();
        assertType(type);
        if ("button".equals(type) && StrUtil.isBlank(req.getPermCode())) {
            throw BizException.badRequest("按钮资源必须指定权限码");
        }
        // 2. 校验父资源存在（0 为根）
        long parentId = IdUtil.toLong(req.getParentId(), "parent_id", 0);
        if (parentId > 0 && resourceMapper.selectById(parentId) == null) {
            throw BizException.badRequest("父资源不存在");
        }
        // 3. 校验权限码唯一（空码不校验，DB 允许多 NULL）
        assertPermCodeFree(req.getPermCode(), null);
        // 3.1 非超管只能写入自己已持有的权限码（对齐 gozero AssertCanSetPermCode）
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
        res.setHidden(IdUtil.toInt(req.getHidden(), "hidden", 0));
        res.setKeepAlive(IdUtil.toInt(req.getKeepAlive(), "keep_alive", 0));
        res.setAffix(IdUtil.toInt(req.getAffix(), "affix", 0));
        res.setSort(IdUtil.toInt(req.getSort(), "sort", 0));
        res.setStatus(IdUtil.toInt(req.getStatus(), "status", 1));
        res.setCreatedBy(operator);
        res.setUpdatedBy(operator);
        resourceMapper.insert(res);
        return IdResp.of(res.getId());
    }

    /**
     * 删除资源：存在子节点则拒绝；级联清理角色绑定。
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(IdsReq req) {
        // 1. 解析并校验存在性
        List<Long> ids = IdUtil.parseIds(req.getIds(), 1000);
        if (ids.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        List<SysResource> resources = new ArrayList<>();
        for (int i = 0; i < ids.size(); i += 500) {
            resources.addAll(resourceMapper.selectByIds(ids.subList(i, Math.min(i + 500, ids.size()))));
        }
        if (resources.size() != ids.size()) {
            throw BizException.badRequest("资源不存在");
        }
        // 1.1 非超管只能删改自己角色资源树内的资源（对齐 gozero AssertCanMutateResources）
        protectSupport.assertCanMutateResources(CurrentUser.userId(), ids);
        // 2. 存在子节点则拒绝
        Long children =
                resourceMapper.selectCount(
                        new LambdaQueryWrapper<SysResource>().in(SysResource::getParentId, ids));
        if (children != null && children > 0) {
            throw BizException.badRequest("资源存在子节点，无法删除");
        }
        // 3. 级联清理角色绑定后删除资源；删除前失效受影响用户的 RBAC 缓存
        for (Long rid : ids) {
            rbacCache.invalidateUsersOfResource(rid);
        }
        for (int i = 0; i < ids.size(); i += 500) {
            List<Long> chunk = ids.subList(i, Math.min(i + 500, ids.size()));
            roleResourceMapper.delete(
                    new LambdaQueryWrapper<RelRoleResource>().in(RelRoleResource::getResourceId, chunk));
            resourceMapper.deleteByIds(chunk);
        }
    }

    /**
     * 资源详情。
     */
    public ResourceItem detail(ResourceDetailQuery query) {
        // 1. 取资源
        long id = IdUtil.requireLong(query.getId(), "id");
        SysResource res = resourceMapper.selectById(id);
        if (res == null) {
            throw BizException.badRequest("资源不存在");
        }
        return resourceConvert.toItem(res);
    }

    /**
     * 资源列表（业务有界：全量资源规模可控）。
     */
    public List<ResourceItem> list(ResourceListQuery query) {
        // 1. 组装过滤条件
        LambdaQueryWrapper<SysResource> wrapper =
                new LambdaQueryWrapper<SysResource>()
                        .eq(
                                StrUtil.isNotBlank(query.getParent_id()),
                                SysResource::getParentId,
                                IdUtil.toLong(query.getParent_id(), "parent_id", 0))
                        .eq(StrUtil.isNotBlank(query.getType()), SysResource::getType, query.getType())
                        .like(StrUtil.isNotBlank(query.getName()), SysResource::getName, query.getName())
                        .eq(
                                StrUtil.isNotBlank(query.getStatus()),
                                SysResource::getStatus,
                                IdUtil.toInt(query.getStatus(), "status", 1))
                        .orderByAsc(SysResource::getSort)
                        .orderByAsc(SysResource::getId);
        return resourceMapper.selectList(wrapper).stream().map(resourceConvert::toItem).toList();
    }

    /**
     * 资源分页列表。
     */
    public PageResult<ResourceItem> page(ResourcePageQuery query) {
        // 1. 解析分页参数
        var page = PageQuery.of(query.getPage(), query.getPage_size());
        // 2. 组装过滤条件
        LambdaQueryWrapper<SysResource> wrapper =
                new LambdaQueryWrapper<SysResource>()
                        .like(StrUtil.isNotBlank(query.getName()), SysResource::getName, query.getName())
                        .eq(StrUtil.isNotBlank(query.getType()), SysResource::getType, query.getType())
                        .eq(
                                StrUtil.isNotBlank(query.getParent_id()),
                                SysResource::getParentId,
                                IdUtil.toLong(query.getParent_id(), "parent_id", 0))
                        .eq(
                                StrUtil.isNotBlank(query.getStatus()),
                                SysResource::getStatus,
                                IdUtil.toInt(query.getStatus(), "status", 1))
                        .orderByAsc(SysResource::getSort)
                        .orderByAsc(SysResource::getId);
        Page<SysResource> result =
                resourceMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(resourceConvert::toItem).toList(),
                page.page(),
                page.pageSize(),
                result.getTotal());
    }

    /**
     * 资源树形列表。
     */
    public List<ResourceNode> tree(ResourceTreeQuery query) {
        // 1. 树接口不承载按钮；按钮按菜单 parent_id 通过 list 接口查询
        String type = StrUtil.trim(query.getType());
        if ("button".equals(type)) {
            return List.of();
        }
        // 2. 一次性拉取过滤后的目录/菜单资源
        LambdaQueryWrapper<SysResource> wrapper =
                new LambdaQueryWrapper<SysResource>()
                        .like(StrUtil.isNotBlank(query.getName()), SysResource::getName, query.getName())
                        .eq(StrUtil.isNotBlank(type), SysResource::getType, type)
                        .in(StrUtil.isBlank(type), SysResource::getType, TREE_TYPES)
                        .eq(
                                StrUtil.isNotBlank(query.getStatus()),
                                SysResource::getStatus,
                                IdUtil.toInt(query.getStatus(), "status", 1))
                        .orderByAsc(SysResource::getSort)
                        .orderByAsc(SysResource::getId);
        List<SysResource> resources = resourceMapper.selectList(wrapper);
        // 3. 按父分组；组内顺序沿用查询排序
        Map<Long, List<SysResource>> byParent =
                resources.stream()
                        .collect(
                                Collectors.groupingBy(
                                        SysResource::getParentId, LinkedHashMap::new, Collectors.toList()));
        // 4. 父缺失的节点保留为根，不静默丢资源
        Set<Long> present = resources.stream().map(SysResource::getId).collect(Collectors.toSet());
        List<ResourceNode> roots = new ArrayList<>();
        for (SysResource res : resources) {
            if (res.getParentId() == 0 || !present.contains(res.getParentId())) {
                roots.add(toNode(res, byParent));
            }
        }
        return roots;
    }

    /**
     * 更新资源：类型 / 权限码唯一性、父级不能为自身或后代。
     */
    public void update(ResourceUpdateReq req) {
        // 1. 存在性校验
        long id = IdUtil.requireLong(req.getId(), "id");
        SysResource exist = resourceMapper.selectById(id);
        if (exist == null) {
            throw BizException.badRequest("资源不存在");
        }
        // 2. 类型与权限码校验
        if (StrUtil.isNotBlank(req.getType())) {
            assertType(req.getType().trim());
        }
        if (StrUtil.isNotBlank(req.getPermCode())) {
            assertPermCodeFree(req.getPermCode(), id);
        }
        // 2.0 更新后若为按钮，必须有权限码（对齐 gozero resource_update）
        String finalType = StrUtil.isNotBlank(req.getType()) ? req.getType().trim() : exist.getType();
        String finalPerm =
                StrUtil.isNotBlank(req.getPermCode()) ? req.getPermCode().trim() : exist.getPermCode();
        if ("button".equals(finalType) && StrUtil.isBlank(finalPerm)) {
            throw BizException.badRequest("按钮资源必须指定权限码");
        }
        // 2.1 非超管只能删改自有资源、只能写入自己已持有的权限码（对齐 gozero）
        long operator = CurrentUser.userId();
        protectSupport.assertCanMutateResources(operator, List.of(id));
        protectSupport.assertCanSetPermCode(operator, req.getPermCode());
        // 3. 父级调整：不能为自身，且不能落入自己的子树
        if (StrUtil.isNotBlank(req.getParentId())) {
            long parentId = IdUtil.toLong(req.getParentId(), "parent_id", 0);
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
                StrUtil.isBlank(req.getParentId())
                        ? null
                        : IdUtil.toLong(req.getParentId(), "parent_id", 0));
        patch.setName(StrUtil.blankToDefault(req.getName(), null));
        patch.setType(StrUtil.blankToDefault(req.getType(), null));
        patch.setPermCode(StrUtil.isBlank(req.getPermCode()) ? null : req.getPermCode().trim());
        patch.setPath(StrUtil.blankToDefault(req.getPath(), null));
        patch.setComponentPath(StrUtil.blankToDefault(req.getComponentPath(), null));
        patch.setRedirect(StrUtil.blankToDefault(req.getRedirect(), null));
        patch.setRouteName(StrUtil.blankToDefault(req.getRouteName(), null));
        patch.setIcon(StrUtil.blankToDefault(req.getIcon(), null));
        patch.setHidden(
                StrUtil.isBlank(req.getHidden()) ? null : IdUtil.toInt(req.getHidden(), "hidden", 0));
        patch.setKeepAlive(
                StrUtil.isBlank(req.getKeepAlive())
                        ? null
                        : IdUtil.toInt(req.getKeepAlive(), "keep_alive", 0));
        patch.setAffix(
                StrUtil.isBlank(req.getAffix()) ? null : IdUtil.toInt(req.getAffix(), "affix", 0));
        patch.setSort(StrUtil.isBlank(req.getSort()) ? null : IdUtil.toInt(req.getSort(), "sort", 0));
        patch.setStatus(
                StrUtil.isBlank(req.getStatus()) ? null : IdUtil.toInt(req.getStatus(), "status", 1));
        patch.setUpdatedBy(CurrentUser.userId());
        resourceMapper.updateById(patch);
        // 资源权限码变更后失效绑定角色持有的用户缓存
        rbacCache.invalidateUsersOfResource(id);
    }

    private void assertType(String type) {
        if (!TYPES.contains(type)) {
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
        // 1. 三段式格式与 gozero / Perm 常量一致
        if (!Perm.valid(code)) {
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
            List<SysResource> children =
                    resourceMapper.selectList(
                            new LambdaQueryWrapper<SysResource>()
                                    .select(SysResource::getId)
                                    .in(SysResource::getParentId, frontier));
            frontier = children.stream().map(SysResource::getId).filter(result::add).toList();
        }
        return result;
    }

    private ResourceNode toNode(SysResource res, Map<Long, List<SysResource>> byParent) {
        // 1. 扁平字段交给 MapStruct
        ResourceNode node = resourceConvert.toNode(res);
        // 2. 子节点递归挂载
        List<ResourceNode> children = new ArrayList<>();
        for (SysResource child : byParent.getOrDefault(res.getId(), List.of())) {
            children.add(toNode(child, byParent));
        }
        node.setChildren(children);
        return node;
    }
}
