package io.github.jiangbyte.light.system.modular.shortcut.service;

import java.util.Objects;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.audit.AuditSummary;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.response.IdsParam;
import io.github.jiangbyte.light.system.modular.resource.entity.SysResource;
import io.github.jiangbyte.light.system.modular.resource.mapper.SysResourceMapper;
import io.github.jiangbyte.light.system.modular.role.entity.RelRoleResource;
import io.github.jiangbyte.light.system.modular.role.entity.SysRole;
import io.github.jiangbyte.light.system.modular.role.mapper.RelRoleResourceMapper;
import io.github.jiangbyte.light.system.modular.role.mapper.SysRoleMapper;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.modular.shortcut.param.ShortcutCreateParam;
import io.github.jiangbyte.light.system.modular.shortcut.result.ShortcutResult;
import io.github.jiangbyte.light.system.modular.shortcut.result.ShortcutListResult;
import io.github.jiangbyte.light.system.modular.shortcut.param.ShortcutUpdateParam;
import io.github.jiangbyte.light.system.modular.shortcut.entity.SysShortcut;
import io.github.jiangbyte.light.system.modular.shortcut.mapper.SysShortcutMapper;
import io.github.jiangbyte.light.system.modular.user.entity.RelUserRole;
import io.github.jiangbyte.light.system.modular.user.mapper.RelUserRoleMapper;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 快捷入口：当前登录人工作台菜单收藏（有界：受唯一约束与菜单规模约束）。
 */
@Service
@RequiredArgsConstructor
public class ShortcutService {

    /**
     * 单用户快捷入口硬上限，list 与 create 共用（对齐 gozero MaxPerUser）。
     */
    private static final int MAX_PER_USER = 8;

    /**
     * 单次删除上限（对齐 gozero shortcutDeleteBatchMax）。
     */
    private static final int DELETE_BATCH_MAX = 30;

    private final SysShortcutMapper shortcutMapper;
    private final SysResourceMapper resourceMapper;
    private final RelUserRoleMapper userRoleMapper;
    private final RelRoleResourceMapper roleResourceMapper;
    private final SysRoleMapper roleMapper;

    /**
     * 创建快捷入口：资源须为启用菜单且在本人资源树内，上限/去重。
     */
    public void create(ShortcutCreateParam req) {
        long operator = CurrentUser.userId();
        // 1. 解析资源并校验存在、类型、启用状态
        long resourceId = (req.getResourceId() == null ? 0L : req.getResourceId());
        if (resourceId == 0) {
            throw BizException.badRequest("请选择菜单资源");
        }
        SysResource res = resourceMapper.selectById(resourceId);
        if (res == null) {
            throw BizException.badRequest("资源不存在");
        }
        requireSelectableMenu(res);
        // 2. 资源须在当前用户资源树内（防钉无权限项）
        if (!ownedResourceIds(operator).contains(resourceId)) {
            throw BizException.forbidden("无权添加该菜单快捷入口");
        }
        // 3. 上限与去重
        Long count =
                shortcutMapper.selectCount(
                        new LambdaQueryWrapper<SysShortcut>().eq(SysShortcut::getUserId, operator));
        if (count != null && count >= MAX_PER_USER) {
            throw BizException.badRequest("快捷入口已达上限");
        }
        Long dup =
                shortcutMapper.selectCount(
                        new LambdaQueryWrapper<SysShortcut>()
                                .eq(SysShortcut::getUserId, operator)
                                .eq(SysShortcut::getResourceId, resourceId));
        if (dup != null && dup > 0) {
            throw BizException.badRequest("该菜单已添加");
        }
        // 4. 落库
        SysShortcut shortcut = new SysShortcut();
        shortcut.setUserId(operator);
        shortcut.setResourceId(resourceId);
        shortcut.setSort((req.getSort() == null ? 0 : req.getSort()));
        shortcut.setCreatedBy(operator);
        shortcut.setUpdatedBy(operator);
        shortcutMapper.insert(shortcut);
        AuditSummary.set("添加快捷入口「" + StrUtil.blankToDefault(res.getName(), "") + "」");
    }

    /**
     * 删除快捷入口（仅本人记录；去重、上限 30）。
     */
    public void delete(IdsParam req) {
        // 1. 去重 + 上限校验（对齐 gozero：超过 30 直接拒绝，不静默截断）
        List<Long> ids = req.getIds();
        List<Long> distinct = new ArrayList<>(new LinkedHashSet<>(ids));
        if (distinct.isEmpty()) {
            throw BizException.badRequest("请选择要删除的快捷入口");
        }
        if (distinct.size() > DELETE_BATCH_MAX) {
            throw BizException.badRequest("单次删除数量超出上限");
        }
        // 2. 仅删本人数据
        for (int i = 0; i < distinct.size(); i += 500) {
            List<Long> chunk = distinct.subList(i, Math.min(i + 500, distinct.size()));
            shortcutMapper.delete(
                    new LambdaQueryWrapper<SysShortcut>()
                            .eq(SysShortcut::getUserId, CurrentUser.userId())
                            .in(SysShortcut::getId, chunk));
        }
        AuditSummary.set("删除快捷入口");
    }

    /**
     * 当前用户快捷入口列表（有界 ≤8；标题/路径/图标由资源现算，路径拼祖先）。
     */
    public ShortcutListResult list() {
        long userId = CurrentUser.userId();
        // 1. 取本人快捷入口（sort 升序、创建升序），上限 MAX_PER_USER
        List<SysShortcut> shortcuts =
                shortcutMapper
                        .selectPage(
                                new Page<>(1, MAX_PER_USER, false),
                                new LambdaQueryWrapper<SysShortcut>()
                                        .eq(SysShortcut::getUserId, userId)
                                        .orderByAsc(SysShortcut::getSort)
                                        .orderByAsc(SysShortcut::getCreatedAt))
                        .getRecords();
        ShortcutListResult resp = new ShortcutListResult();
        if (shortcuts.isEmpty()) {
            resp.setItems(new ArrayList<>());
            return resp;
        }
        // 2. 批量加载资源及祖先闭包（禁止 N+1）
        List<Long> resourceIds = shortcuts.stream().map(SysShortcut::getResourceId).toList();
        Map<Long, SysResource> resMap = loadResourceClosure(resourceIds);
        // 3. 组装（资源被删的保留占位，不静默丢行）；path 由祖先闭包拼完整路由
        List<ShortcutResult> items = new ArrayList<>(shortcuts.size());
        for (SysShortcut shortcut : shortcuts) {
            SysResource res = resMap.get(shortcut.getResourceId());
            ShortcutResult item = toShortcutItem(shortcut, res);
            if (res != null) {
                item.setPath(resolveFullPath(resMap, res.getId()));
            }
            items.add(item);
        }
        resp.setItems(items);
        return resp;
    }

    /**
     * 更新快捷入口（仅本人记录；换资源时校验菜单/启用/归属/唯一）。
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(ShortcutUpdateParam req) {
        long userId = CurrentUser.userId();
        // 1. 校验记录存在；他人记录 → 403
        long id = req.getId();
        SysShortcut exist = shortcutMapper.selectById(id);
        if (exist == null) {
            throw BizException.of(404, "快捷入口不存在");
        }
        if (exist.getUserId() == null || exist.getUserId() != userId) {
            throw BizException.forbidden("无权修改他人快捷入口");
        }
        String title = "";
        // 2. 可选更换资源：类型/启用/归属/唯一 全面校验
        Long newResourceId = null;
        if (req.getResourceId() != null) {
            long resourceId = (req.getResourceId() == null ? 0L : req.getResourceId());
            if (resourceId == 0) {
                throw BizException.badRequest("资源不存在");
            }
            SysResource res = resourceMapper.selectById(resourceId);
            if (res == null) {
                throw BizException.badRequest("资源不存在");
            }
            requireSelectableMenu(res);
            if (resourceId != exist.getResourceId()) {
                if (!ownedResourceIds(userId).contains(resourceId)) {
                    throw BizException.forbidden("无权添加该菜单快捷入口");
                }
                Long dup =
                        shortcutMapper.selectCount(
                                new LambdaQueryWrapper<SysShortcut>()
                                        .eq(SysShortcut::getUserId, userId)
                                        .eq(SysShortcut::getResourceId, resourceId));
                if (dup != null && dup > 0) {
                    throw BizException.badRequest("该菜单已添加");
                }
            }
            newResourceId = resourceId;
            title = StrUtil.blankToDefault(res.getName(), "");
        }
        // 3. 按需更新
        SysShortcut patch = new SysShortcut();
        patch.setId(id);
        patch.setResourceId(newResourceId);
        patch.setSort(req.getSort() == null ? null : (req.getSort() == null ? 0 : req.getSort()));
        patch.setUpdatedBy(userId);
        shortcutMapper.updateById(patch);
        if (title.isEmpty()) {
            SysResource current =
                    resourceMapper.selectById(
                            patch.getResourceId() == null ? exist.getResourceId() : patch.getResourceId());
            title = current == null ? "" : StrUtil.blankToDefault(current.getName(), "");
        }
        AuditSummary.set("更新快捷入口「" + title + "」");
    }

    /**
     * 资源须为启用中的菜单（对齐 gozero：type=menu 且 status=1）。
     */
    private void requireSelectableMenu(SysResource res) {
        if (!"menu".equals(res.getType())) {
            throw BizException.badRequest("只能选择菜单类型资源");
        }
        if (res.getStatus() == null || res.getStatus() != 1) {
            throw BizException.badRequest("资源已停用");
        }
    }

    /**
     * 当前用户资源树 ID 集合（用户 → 启用角色 → 资源），对齐 gozero Resource.ListByUser。
     */
    private Set<Long> ownedResourceIds(long userId) {
        List<Long> roleIds =
                userRoleMapper
                        .selectList(
                                new LambdaQueryWrapper<RelUserRole>()
                                        .select(RelUserRole::getRoleId)
                                        .eq(RelUserRole::getUserId, userId))
                        .stream()
                        .map(RelUserRole::getRoleId)
                        .distinct()
                        .toList();
        if (roleIds.isEmpty()) {
            return Set.of();
        }
        List<Long> enabled = new ArrayList<>();
        for (int i = 0; i < roleIds.size(); i += 500) {
            List<Long> chunk = roleIds.subList(i, Math.min(i + 500, roleIds.size()));
            roleMapper
                    .selectList(
                            new LambdaQueryWrapper<SysRole>()
                                    .select(SysRole::getId)
                                    .in(SysRole::getId, chunk)
                                    .eq(SysRole::getStatus, 1))
                    .forEach(r -> enabled.add(r.getId()));
        }
        if (enabled.isEmpty()) {
            return Set.of();
        }
        Set<Long> resourceIds = new HashSet<>();
        for (int i = 0; i < enabled.size(); i += 500) {
            List<Long> chunk = enabled.subList(i, Math.min(i + 500, enabled.size()));
            roleResourceMapper
                    .selectList(
                            new LambdaQueryWrapper<RelRoleResource>()
                                    .select(RelRoleResource::getResourceId)
                                    .in(RelRoleResource::getRoleId, chunk))
                    .forEach(r -> resourceIds.add(r.getResourceId()));
        }
        return resourceIds;
    }

    /**
     * 加载资源及祖先闭包（按父链上溯，禁止 N+1）。
     */
    private Map<Long, SysResource> loadResourceClosure(List<Long> seedIds) {
        Map<Long, SysResource> resMap = new HashMap<>();
        List<Long> pending = new ArrayList<>(new LinkedHashSet<>(seedIds));
        while (!pending.isEmpty()) {
            List<Long> next = new ArrayList<>();
            for (int i = 0; i < pending.size(); i += 500) {
                List<Long> chunk = pending.subList(i, Math.min(i + 500, pending.size()));
                for (SysResource row : resourceMapper.selectByIds(chunk)) {
                    if (resMap.putIfAbsent(row.getId(), row) == null
                            && row.getParentId() != null
                            && row.getParentId() > 0
                            && !resMap.containsKey(row.getParentId())) {
                        next.add(row.getParentId());
                    }
                }
            }
            pending = new ArrayList<>(new LinkedHashSet<>(next));
        }
        return resMap;
    }

    /**
     * 自叶到根收集 path 段后反转拼出完整路由（对齐 gozero resolveFullPath）。
     */
    private String resolveFullPath(Map<Long, SysResource> resMap, long id) {
        SysResource cur = resMap.get(id);
        if (cur == null) {
            return "";
        }
        List<String> segments = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        while (cur != null) {
            if (!seen.add(cur.getId())) {
                break;
            }
            String p = StrUtil.trimToEmpty(cur.getPath());
            if (!p.isEmpty()) {
                segments.add(p);
                if (p.startsWith("/")) {
                    break;
                }
            }
            if (cur.getParentId() == null || cur.getParentId() == 0) {
                break;
            }
            cur = resMap.get(cur.getParentId());
        }
        String full = "";
        for (int i = segments.size() - 1; i >= 0; i--) {
            full = joinRoutePath(full, segments.get(i));
        }
        return full;
    }

    /**
     * 拼接路由：绝对段直接用，相对段挂到父路径下（对齐 gozero joinRoutePath）。
     */
    private static String joinRoutePath(String parent, String segment) {
        String seg = StrUtil.trimToEmpty(segment);
        if (seg.isEmpty()) {
            return parent;
        }
        if (seg.startsWith("/")) {
            return cleanPath(seg);
        }
        if (parent.isEmpty() || "/".equals(parent)) {
            return cleanPath("/" + seg);
        }
        return cleanPath(parent + "/" + seg);
    }

    /**
     * 简化版 path.Clean：消除空段与 . / ..，保留绝对前缀。
     */
    private static String cleanPath(String p) {
        boolean absolute = p.startsWith("/");
        Deque<String> stack = new ArrayDeque<>();
        for (String seg : p.split("/")) {
            if (seg.isEmpty() || ".".equals(seg)) {
                continue;
            }
            if ("..".equals(seg)) {
                if (!stack.isEmpty()) {
                    stack.removeLast();
                }
                continue;
            }
            stack.addLast(seg);
        }
        String joined = String.join("/", stack);
        return absolute ? "/" + joined : joined;
    }

    /**
     * 快捷入口行 → 出站 DTO；关联资源缺失时展示字段空串占位。
     */
    private ShortcutResult toShortcutItem(SysShortcut shortcut, SysResource resource) {
        // 1. 拷贝快捷入口主键与排序等字段
        ShortcutResult item = BeanUtil.toBean(shortcut, ShortcutResult.class);
        // 2. 从资源补齐标题/路径/图标（资源被删则空串）
        if (resource == null) {
            item.setTitle("");
            item.setPath("");
            item.setIcon("");
        } else {
            item.setTitle(StrUtil.blankToDefault(resource.getName(), ""));
            item.setPath(resource.getPath());
            item.setIcon(resource.getIcon());
        }
        return item;
    }


}
