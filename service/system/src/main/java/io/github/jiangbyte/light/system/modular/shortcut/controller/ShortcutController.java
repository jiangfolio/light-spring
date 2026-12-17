package io.github.jiangbyte.light.system.modular.shortcut.controller;

import io.github.jiangbyte.light.common.audit.AuditLog;

import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.response.IdsParam;
import io.github.jiangbyte.light.system.modular.shortcut.param.ShortcutCreateParam;
import io.github.jiangbyte.light.system.modular.shortcut.result.ShortcutListResult;
import io.github.jiangbyte.light.system.modular.shortcut.param.ShortcutUpdateParam;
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
@AuditLog(module = "快捷入口")
public class ShortcutController {

    private final ShortcutService shortcutService;

    /**
     * 快捷入口-创建。
     */
    @AuditLog(
            module = "快捷入口",
            name = "创建",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "快捷入口：创建",
            failSummary = "快捷入口：创建失败：#{#safeError}")
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody @Valid ShortcutCreateParam req) {
        shortcutService.create(req);
        return ApiResponse.ok();
    }

    /**
     * 快捷入口-删除。
     */
    @AuditLog(
            module = "快捷入口",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "快捷入口：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "快捷入口：删除失败：#{#safeError}")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsParam req) {
        shortcutService.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 快捷入口-列表（当前登录人）。
     */
    @AuditLog(
            module = "快捷入口",
            name = "查询列表",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "快捷入口：查询列表",
            failSummary = "快捷入口：查询列表失败：#{#safeError}")
    @GetMapping("/list")
    public ApiResponse<ShortcutListResult> list() {
        return ApiResponse.ok(shortcutService.list());
    }

    /**
     * 快捷入口-更新。
     */
    @AuditLog(
            module = "快捷入口",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "快捷入口：修改",
            failSummary = "快捷入口：修改失败：#{#safeError}")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid ShortcutUpdateParam req) {
        shortcutService.update(req);
        return ApiResponse.ok();
    }
}
