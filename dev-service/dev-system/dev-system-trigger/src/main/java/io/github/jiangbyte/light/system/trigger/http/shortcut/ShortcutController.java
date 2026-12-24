package io.github.jiangbyte.light.system.trigger.http.shortcut;

import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.shared.core.response.IdsParam;
import io.github.jiangbyte.light.system.api.shortcut.IShortcutApi;
import io.github.jiangbyte.light.system.api.shortcut.param.ShortcutCreateParam;
import io.github.jiangbyte.light.system.api.shortcut.result.ShortcutListResult;
import io.github.jiangbyte.light.system.api.shortcut.param.ShortcutUpdateParam;
import io.github.jiangbyte.light.system.cases.shortcut.service.IShortcutCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.github.jiangbyte.light.shared.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 快捷入口接口（登录即可操作自己的）。
 */
@Tag(name = "快捷入口接口（登录即可操作自己的）")
@RestController
@RequestMapping("/api/v1/shortcut")
@RequiredArgsConstructor
@AuditLog(module = "快捷入口")
public class ShortcutController implements IShortcutApi {

    private final IShortcutCase shortcutCase;

    /**
     * 快捷入口-创建。
     */
    @Override
    @AuditLog(
            module = "快捷入口",
            name = "创建",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "快捷入口：创建",
            failSummary = "快捷入口：创建失败：#{#safeError}")
    @Operation(summary = "快捷入口-创建")
    @NoRepeat
    @PostMapping("/create")
    public Result<Void> create(@RequestBody @Valid ShortcutCreateParam req) {
        shortcutCase.create(req);
        return Result.success();
    }

    /**
     * 快捷入口-删除。
     */
    @Override
    @AuditLog(
            module = "快捷入口",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "快捷入口：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "快捷入口：删除失败：#{#safeError}")
    @Operation(summary = "快捷入口-删除")
    @NoRepeat
    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody @Valid IdsParam req) {
        shortcutCase.delete(req);
        return Result.success();
    }

    /**
     * 快捷入口-列表（当前登录人）。
     */
    @Override
    @AuditLog(
            module = "快捷入口",
            name = "查询列表",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "快捷入口：查询列表",
            failSummary = "快捷入口：查询列表失败：#{#safeError}")
    @Operation(summary = "快捷入口-列表（当前登录人）")
    @GetMapping("/list")
    public Result<ShortcutListResult> list() {
        return Result.success(shortcutCase.list());
    }

    /**
     * 快捷入口-更新。
     */
    @Override
    @AuditLog(
            module = "快捷入口",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "快捷入口：修改",
            failSummary = "快捷入口：修改失败：#{#safeError}")
    @Operation(summary = "快捷入口-更新")
    @NoRepeat
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Valid ShortcutUpdateParam req) {
        shortcutCase.update(req);
        return Result.success();
    }
}
