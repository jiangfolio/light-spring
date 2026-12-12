package io.github.jiangbyte.light.system.api.shortcut;

import io.github.jiangbyte.light.system.api.shortcut.dto.ShortcutCreateReq;
import io.github.jiangbyte.light.system.api.shortcut.dto.ShortcutListResp;
import io.github.jiangbyte.light.system.api.shortcut.dto.ShortcutUpdateReq;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;

/**
 * 快捷入口 HTTP 契约（登录即可操作自己的）。
 */
public interface IShortcutApi {

    /**
     * 快捷入口-创建。
     */
    ApiResponse<IdResp> create(ShortcutCreateReq req);

    /**
     * 快捷入口-删除。
     */
    ApiResponse<Void> delete(IdsReq req);

    /**
     * 快捷入口-列表（当前登录人）。
     */
    ApiResponse<ShortcutListResp> list();

    /**
     * 快捷入口-更新。
     */
    ApiResponse<Void> update(ShortcutUpdateReq req);
}
