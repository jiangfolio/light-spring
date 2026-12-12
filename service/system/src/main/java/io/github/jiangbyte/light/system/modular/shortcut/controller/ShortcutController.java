package io.github.jiangbyte.light.system.modular.shortcut.controller;

import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.response.IdResp;
import io.github.jiangbyte.light.common.response.IdsReq;
import io.github.jiangbyte.light.system.modular.shortcut.dto.ShortcutCreateReq;
import io.github.jiangbyte.light.system.modular.shortcut.dto.ShortcutListResp;
import io.github.jiangbyte.light.system.modular.shortcut.dto.ShortcutUpdateReq;
import io.github.jiangbyte.light.system.modular.shortcut.service.ShortcutService;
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
public class ShortcutController {

    private final ShortcutService shortcutService;

    /**
     * 快捷入口-创建。
     */
    @PostMapping("/create")
    public ApiResponse<IdResp> create(@RequestBody @Valid ShortcutCreateReq req) {
        return ApiResponse.ok(shortcutService.create(req));
    }

    /**
     * 快捷入口-删除。
     */
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
        shortcutService.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 快捷入口-列表（当前登录人）。
     */
    @GetMapping("/list")
    public ApiResponse<ShortcutListResp> list() {
        return ApiResponse.ok(shortcutService.list());
    }

    /**
     * 快捷入口-更新。
     */
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid ShortcutUpdateReq req) {
        shortcutService.update(req);
        return ApiResponse.ok();
    }
}
