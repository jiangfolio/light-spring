package io.github.jiangbyte.light.system.cases.shortcut.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.api.shortcut.dto.ShortcutCreateReq;
import io.github.jiangbyte.light.system.api.shortcut.dto.ShortcutItem;
import io.github.jiangbyte.light.system.api.shortcut.dto.ShortcutListResp;
import io.github.jiangbyte.light.system.api.shortcut.dto.ShortcutUpdateReq;
import io.github.jiangbyte.light.system.cases.shortcut.convert.ShortcutConvert;
import io.github.jiangbyte.light.system.domain.shortcut.adapter.repository.IShortcutRepository;
import io.github.jiangbyte.light.system.domain.shortcut.model.entity.ShortcutEntity;
import io.github.jiangbyte.light.system.domain.shortcut.model.valobj.ResourceNode;
import io.github.jiangbyte.light.system.domain.shortcut.service.IShortcutService;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAuditPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;
import io.github.jiangbyte.light.types.util.IdUtil;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 快捷入口应用服务：当前登录人工作台菜单收藏（有界：受唯一约束与菜单规模约束）。
 */
@Service
@RequiredArgsConstructor
public class ShortcutCase implements IShortcutCase {

    /**
     * 单次删除上限（对齐 gozero shortcutDeleteBatchMax）。
     */
    private static final int DELETE_BATCH_MAX = 30;

    private final IShortcutRepository repository;
    private final IShortcutService domainService;
    private final ShortcutConvert shortcutConvert;
    private final IAuditPort audit;
    private final ICurrentUserPort currentUser;

    /**
     * 创建快捷入口：资源须为启用菜单且在本人资源树内，上限/去重。
     */
    @Override
    public IdResp create(ShortcutCreateReq req) {
        long operator = currentUser.userId();
        // 1. 解析资源并校验存在、类型、启用状态
        long resourceId = IdUtil.toLong(req.getResourceId(), "resource_id", 0);
        if (resourceId == 0) {
            throw BizException.badRequest("请选择菜单资源");
        }
        ResourceNode res = domainService.requireSelectableMenu(resourceId);
        // 2. 资源须在当前用户资源树内（防钉无权限项）
        domainService.requireOwnership(operator, resourceId);
        // 3. 上限与去重
        domainService.requireAddable(operator, resourceId);
        // 4. 落库
        ShortcutEntity shortcut = new ShortcutEntity();
        shortcut.setUserId(operator);
        shortcut.setResourceId(resourceId);
        shortcut.setSort(IdUtil.toInt(req.getSort(), "sort", 0));
        shortcut.setCreatedBy(operator);
        shortcut.setUpdatedBy(operator);
        long id = repository.save(shortcut);
        audit.setSummary("添加快捷入口「" + StrUtil.blankToDefault(res.getName(), "") + "」");
        return IdResp.of(id);
    }

    /**
     * 删除快捷入口（仅本人记录；去重、上限 30）。
     */
    @Override
    public void delete(IdsReq req) {
        // 1. 去重 + 上限校验（对齐 gozero：超过 30 直接拒绝，不静默截断）
        List<Long> ids = IdUtil.parseIds(req.getIds(), Integer.MAX_VALUE);
        List<Long> distinct = new ArrayList<>(new LinkedHashSet<>(ids));
        if (distinct.isEmpty()) {
            throw BizException.badRequest("请选择要删除的快捷入口");
        }
        if (distinct.size() > DELETE_BATCH_MAX) {
            throw BizException.badRequest("单次删除数量超出上限");
        }
        // 2. 仅删本人数据
        repository.deleteByIdsAndUser(distinct, currentUser.userId());
        audit.setSummary("删除快捷入口");
    }

    /**
     * 当前用户快捷入口列表（有界 ≤8；标题/路径/图标由资源现算，路径拼祖先）。
     */
    @Override
    public ShortcutListResp list() {
        long userId = currentUser.userId();
        // 1. 取本人快捷入口（sort 升序、创建升序），上限 MAX_PER_USER
        List<ShortcutEntity> shortcuts = repository.listByUser(userId, domainService.maxPerUser());
        ShortcutListResp resp = new ShortcutListResp();
        if (shortcuts.isEmpty()) {
            resp.setItems(new ArrayList<>());
            return resp;
        }
        // 2. 批量加载资源及祖先闭包（禁止 N+1）
        List<Long> resourceIds = shortcuts.stream().map(ShortcutEntity::getResourceId).toList();
        Map<Long, ResourceNode> resMap = repository.loadResourceClosure(resourceIds);
        // 3. 组装（资源被删的保留占位，不静默丢行）；path 由祖先闭包拼完整路由
        List<ShortcutItem> items = new ArrayList<>(shortcuts.size());
        for (ShortcutEntity shortcut : shortcuts) {
            ResourceNode res = resMap.get(shortcut.getResourceId());
            ShortcutItem item = shortcutConvert.toItem(shortcut, res);
            if (res != null) {
                item.setPath(domainService.resolveFullPath(resMap, res.getId()));
            }
            items.add(item);
        }
        resp.setItems(items);
        return resp;
    }

    /**
     * 更新快捷入口（仅本人记录；换资源时校验菜单/启用/归属/唯一）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ShortcutUpdateReq req) {
        long userId = currentUser.userId();
        // 1. 校验记录存在；他人记录 → 403
        long id = IdUtil.requireLong(req.getId(), "id");
        ShortcutEntity exist = repository.findById(id);
        if (exist == null) {
            throw BizException.of(404, "快捷入口不存在");
        }
        if (exist.getUserId() == null || exist.getUserId() != userId) {
            throw BizException.forbidden("无权修改他人快捷入口");
        }
        String title = "";
        // 2. 可选更换资源：类型/启用/归属/唯一 全面校验
        Long newResourceId = null;
        if (StrUtil.isNotBlank(req.getResourceId())) {
            long resourceId = IdUtil.toLong(req.getResourceId(), "resource_id", 0);
            if (resourceId == 0) {
                throw BizException.badRequest("资源不存在");
            }
            ResourceNode res = domainService.requireSelectableMenu(resourceId);
            if (resourceId != exist.getResourceId()) {
                domainService.requireOwnership(userId, resourceId);
                domainService.requireNotDuplicate(userId, resourceId);
            }
            newResourceId = resourceId;
            title = StrUtil.blankToDefault(res.getName(), "");
        }
        // 3. 按需更新
        ShortcutEntity patch = new ShortcutEntity();
        patch.setId(id);
        patch.setResourceId(newResourceId);
        patch.setSort(StrUtil.isBlank(req.getSort()) ? null : IdUtil.toInt(req.getSort(), "sort", 0));
        patch.setUpdatedBy(userId);
        repository.updateById(patch);
        if (title.isEmpty()) {
            ResourceNode current =
                    repository.findResourceById(
                            patch.getResourceId() == null
                                    ? exist.getResourceId()
                                    : patch.getResourceId());
            title = current == null ? "" : StrUtil.blankToDefault(current.getName(), "");
        }
        audit.setSummary("更新快捷入口「" + title + "」");
    }
}
