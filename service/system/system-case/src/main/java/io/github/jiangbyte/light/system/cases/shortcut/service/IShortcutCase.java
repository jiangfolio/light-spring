package io.github.jiangbyte.light.system.cases.shortcut.service;

import io.github.jiangbyte.light.system.api.shortcut.dto.ShortcutCreateReq;
import io.github.jiangbyte.light.system.api.shortcut.dto.ShortcutListResp;
import io.github.jiangbyte.light.system.api.shortcut.dto.ShortcutUpdateReq;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;

/**
 * 快捷入口应用服务用例契约。
 */
public interface IShortcutCase {

    /**
     * 创建快捷入口：资源须为启用菜单且在本人资源树内，上限/去重。
     */
    IdResp create(ShortcutCreateReq req);

    /**
     * 删除快捷入口（仅本人记录；去重、上限 30）。
     */
    void delete(IdsReq req);

    /**
     * 当前用户快捷入口列表（有界 ≤8；标题/路径/图标由资源现算，路径拼祖先）。
     */
    ShortcutListResp list();

    /**
     * 更新快捷入口（仅本人记录；换资源时校验菜单/启用/归属/唯一）。
     */
    void update(ShortcutUpdateReq req);
}
