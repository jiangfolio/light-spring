package io.github.jiangbyte.light.system.domain.shortcut.service;

import io.github.jiangbyte.light.system.domain.shortcut.model.valobj.ResourceNodeResult;

import java.util.Map;

/**
 * 快捷入口领域服务：上限、去重、菜单可选性、归属与路由拼接规则。
 */
public interface IShortcutService {

    /** 单用户快捷入口硬上限。 */
    int maxPerUser();

    /** 资源须存在且为启用中的菜单；返回只读资源模型。 */
    ResourceNodeResult requireSelectableMenu(long resourceId);

    /** 资源须在当前用户资源树内（防钉无权限项）。 */
    void requireOwnership(long userId, long resourceId);

    /** 新增前置：未达上限且未重复收藏。 */
    void requireAddable(long userId, long resourceId);

    /** 更换资源前置：未重复收藏。 */
    void requireNotDuplicate(long userId, long resourceId);

    /** 自叶到根拼接完整路由（对齐 gozero resolveFullPath）。 */
    String resolveFullPath(Map<Long, ResourceNodeResult> resources, long resourceId);
}
