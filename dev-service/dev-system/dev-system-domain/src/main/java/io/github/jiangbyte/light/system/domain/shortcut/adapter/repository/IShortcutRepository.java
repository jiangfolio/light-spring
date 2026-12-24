package io.github.jiangbyte.light.system.domain.shortcut.adapter.repository;

import io.github.jiangbyte.light.system.domain.shortcut.model.entity.ShortcutEntity;
import io.github.jiangbyte.light.system.domain.shortcut.model.valobj.ResourceNodeResult;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 快捷入口仓储端口：领域只声明「要存什么/取什么」，实现落在 infrastructure。
 */
public interface IShortcutRepository {

    /** 新增快捷入口，返回自增主键。 */
    long save(ShortcutEntity shortcut);

    ShortcutEntity findById(long id);

    /** 按 ID 更新非空列（null 不覆盖）。 */
    void updateById(ShortcutEntity patch);

    /** 当前用户快捷入口（sort 升序、创建升序，最多 limit 条）。 */
    List<ShortcutEntity> listByUser(long userId, int limit);

    /** 当前用户快捷入口数量。 */
    long countByUser(long userId);

    /** 当前用户是否已收藏该资源。 */
    long countByUserAndResource(long userId, long resourceId);

    /** 仅删除属于该用户的指定记录（分片）。 */
    void deleteByIdsAndUser(List<Long> ids, long userId);

    /** 按 ID 查菜单资源只读模型。 */
    ResourceNodeResult findResourceById(long id);

    /** 批量加载资源及祖先闭包（按父链上溯，禁止 N+1）。 */
    Map<Long, ResourceNodeResult> loadResourceClosure(List<Long> seedIds);

    /** 当前用户资源树 ID 集合（用户 → 启用角色 → 资源）。 */
    Set<Long> ownedResourceIds(long userId);
}
