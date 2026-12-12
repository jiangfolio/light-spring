package io.github.jiangbyte.light.system.trigger.http.shortcut;

import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;
import io.github.jiangbyte.light.system.api.shortcut.IShortcutApi;
import io.github.jiangbyte.light.system.api.shortcut.dto.ShortcutCreateReq;
import io.github.jiangbyte.light.system.api.shortcut.dto.ShortcutListResp;
import io.github.jiangbyte.light.system.api.shortcut.dto.ShortcutUpdateReq;
import io.github.jiangbyte.light.system.cases.shortcut.service.IShortcutCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 快捷入口接口（登录即可操作自己的）。
 */
@RestController
@RequestMapping("/api/v1/shortcut")
@RequiredArgsConstructor
public class ShortcutController implements IShortcutApi {

    private final IShortcutCase shortcutCase;

    /**
     * 快捷入口-创建。
     */
    @Override
    @PostMapping("/create")
    public ApiResponse<IdResp> create(@RequestBody @Valid ShortcutCreateReq req) {
        return ApiResponse.ok(shortcutCase.create(req));
    }

    /**
     * 快捷入口-删除。
     */
    @Override
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
        shortcutCase.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 快捷入口-列表（当前登录人）。
     */
    @Override
    @GetMapping("/list")
    public ApiResponse<ShortcutListResp> list() {
        return ApiResponse.ok(shortcutCase.list());
    }

    /**
     * 快捷入口-更新。
     */
    @Override
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid ShortcutUpdateReq req) {
        shortcutCase.update(req);
        return ApiResponse.ok();
    }
}
