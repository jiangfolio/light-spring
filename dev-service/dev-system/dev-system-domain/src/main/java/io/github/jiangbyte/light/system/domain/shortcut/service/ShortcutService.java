package io.github.jiangbyte.light.system.domain.shortcut.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.domain.shortcut.adapter.repository.IShortcutRepository;
import io.github.jiangbyte.light.system.domain.shortcut.model.valobj.ResourceNodeResult;
import io.github.jiangbyte.light.shared.core.exception.BizException;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import io.github.jiangbyte.light.system.domain.resource.enums.ResourceType;

/**
 * 快捷入口领域服务实现：本用户上限/去重、菜单可选性与路由拼接。
 */
@Service
@RequiredArgsConstructor
public class ShortcutService implements IShortcutService {

    /**
     * 单用户快捷入口硬上限，list 与 create 共用。
     */
    private static final int MAX_PER_USER = 8;

    private final IShortcutRepository repository;

    @Override
    public int maxPerUser() {
        return MAX_PER_USER;
    }

    @Override
    public ResourceNodeResult requireSelectableMenu(long resourceId) {
        ResourceNodeResult resource = repository.findResourceById(resourceId);
        if (resource == null) {
            throw BizException.badRequest("资源不存在");
        }
        if (!ResourceType.MENU.matches(resource.getType())) {
            throw BizException.badRequest("只能选择菜单类型资源");
        }
        if (resource.getStatus() == null || resource.getStatus() != 1) {
            throw BizException.badRequest("资源已停用");
        }
        return resource;
    }

    @Override
    public void requireOwnership(long userId, long resourceId) {
        if (!repository.ownedResourceIds(userId).contains(resourceId)) {
            throw BizException.forbidden("无权添加该菜单快捷入口");
        }
    }

    @Override
    public void requireAddable(long userId, long resourceId) {
        if (repository.countByUser(userId) >= MAX_PER_USER) {
            throw BizException.badRequest("快捷入口已达上限");
        }
        requireNotDuplicate(userId, resourceId);
    }

    @Override
    public void requireNotDuplicate(long userId, long resourceId) {
        if (repository.countByUserAndResource(userId, resourceId) > 0) {
            throw BizException.badRequest("该菜单已添加");
        }
    }

    @Override
    public String resolveFullPath(Map<Long, ResourceNodeResult> resources, long resourceId) {
        ResourceNodeResult cur = resources.get(resourceId);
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
            cur = resources.get(cur.getParentId());
        }
        String full = "";
        for (int i = segments.size() - 1; i >= 0; i--) {
            full = joinRoutePath(full, segments.get(i));
        }
        return full;
    }

    /**
     * 拼接路由：绝对段直接用，相对段挂到父路径下。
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
}
