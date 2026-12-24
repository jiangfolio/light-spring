package io.github.jiangbyte.light.system.api.shortcut;

import io.github.jiangbyte.light.system.api.shortcut.param.ShortcutCreateParam;
import io.github.jiangbyte.light.system.api.shortcut.result.ShortcutListResult;
import io.github.jiangbyte.light.system.api.shortcut.param.ShortcutUpdateParam;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.shared.core.response.IdsParam;

/**
 * 快捷入口 HTTP 契约（登录即可操作自己的）。
 */
public interface IShortcutApi {

    /**
     * 快捷入口-创建。
     */
    Result<Void> create(ShortcutCreateParam req);

    /**
     * 快捷入口-删除。
     */
    Result<Void> delete(IdsParam req);

    /**
     * 快捷入口-列表（当前登录人）。
     */
    Result<ShortcutListResult> list();

    /**
     * 快捷入口-更新。
     */
    Result<Void> update(ShortcutUpdateParam req);
}
