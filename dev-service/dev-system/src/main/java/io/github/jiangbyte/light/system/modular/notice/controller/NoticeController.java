package io.github.jiangbyte.light.system.modular.notice.controller;

import io.github.jiangbyte.light.common.core.response.IdParam;

import io.github.jiangbyte.light.common.core.LoginTypes;
import io.github.jiangbyte.light.common.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.core.response.Result;
import io.github.jiangbyte.light.common.core.response.IdsParam;
import io.github.jiangbyte.light.system.modular.notice.param.NoticeCreateParam;
import io.github.jiangbyte.light.system.modular.notice.result.NoticeResult;
import io.github.jiangbyte.light.system.modular.notice.param.NoticePageParam;
import io.github.jiangbyte.light.system.modular.notice.param.NoticeUpdateParam;
import io.github.jiangbyte.light.system.modular.notice.service.NoticeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.github.jiangbyte.light.common.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 通知公告管理接口。
 */
@Tag(name = "通知公告管理接口")
@RestController
@RequestMapping("/api/v1/notice")
@RequiredArgsConstructor
@AuditLog(module = "公告")
public class NoticeController {

    private final NoticeService noticeService;

    /**
     * 公告-创建。
     */
    @SaCheckPermission(value = "system:notice:create", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "创建",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "公告：创建",
            failSummary = "公告：创建失败：#{#safeError}")
    @Operation(summary = "公告-创建")
    @NoRepeat
    @PostMapping("/create")
    public Result<Void> create(@RequestBody @Valid NoticeCreateParam req) {
        noticeService.create(req);
        return Result.success();
    }

    /**
     * 公告-删除。
     */
    @SaCheckPermission(value = "system:notice:delete", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "公告：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "公告：删除失败：#{#safeError}")
    @Operation(summary = "公告-删除")
    @NoRepeat
    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody @Valid IdsParam req) {
        noticeService.delete(req);
        return Result.success();
    }

    /**
     * 公告-详情。
     */
    @SaCheckPermission(value = "system:notice:detail", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "公告：查询详情",
            failSummary = "公告：查询详情失败：#{#safeError}")
    @Operation(summary = "公告-详情")
    @GetMapping("/detail")
    public Result<NoticeResult> detail(IdParam query) {
        return Result.success(noticeService.detail(query));
    }

    /**
     * 公告-分页列表。
     */
    @SaCheckPermission(value = "system:notice:page", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "公告：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "公告：分页查询失败：#{#safeError}")
    @Operation(summary = "公告-分页列表")
    @GetMapping("/page")
    public Result<Page<NoticeResult>> page(NoticePageParam query, Page<NoticeResult> page) {
        return Result.success(noticeService.page(page, query));
    }

    /**
     * 公告-更新。
     */
    @SaCheckPermission(value = "system:notice:update", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "公告：修改",
            failSummary = "公告：修改失败：#{#safeError}")
    @Operation(summary = "公告-更新")
    @NoRepeat
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Valid NoticeUpdateParam req) {
        noticeService.update(req);
        return Result.success();
    }
}
