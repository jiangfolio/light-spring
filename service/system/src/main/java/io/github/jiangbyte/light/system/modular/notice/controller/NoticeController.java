package io.github.jiangbyte.light.system.modular.notice.controller;

import io.github.jiangbyte.light.common.auth.LoginTypes;
import io.github.jiangbyte.light.common.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.response.IdsParam;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.notice.param.NoticeCreateParam;
import io.github.jiangbyte.light.system.modular.notice.param.NoticeDetailParam;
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

/**
 * 通知公告管理接口。
 */
@RestController
@RequestMapping("/api/v1/notice")
@RequiredArgsConstructor
@AuditLog(module = "公告")
public class NoticeController {

    private final NoticeService noticeService;

    /**
     * 公告-创建。
     */
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_CREATE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "创建",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "公告：创建",
            failSummary = "公告：创建失败：#{#safeError}")
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody @Valid NoticeCreateParam req) {
        noticeService.create(req);
        return ApiResponse.ok();
    }

    /**
     * 公告-删除。
     */
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_DELETE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "删除",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "公告：删除，请求 #{#p0?.ids?.size() ?: 0} 个",
            failSummary = "公告：删除失败：#{#safeError}")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsParam req) {
        noticeService.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 公告-详情。
     */
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_DETAIL, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "公告：查询详情",
            failSummary = "公告：查询详情失败：#{#safeError}")
    @GetMapping("/detail")
    public ApiResponse<NoticeResult> detail(NoticeDetailParam query) {
        return ApiResponse.ok(noticeService.detail(query));
    }

    /**
     * 公告-分页列表。
     */
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_PAGE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "公告：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "公告：分页查询失败：#{#safeError}")
    @GetMapping("/page")
    public ApiResponse<Page<NoticeResult>> page(NoticePageParam query, Page<NoticeResult> page) {
        return ApiResponse.ok(noticeService.page(page, query));
    }

    /**
     * 公告-更新。
     */
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_UPDATE, type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "公告",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "公告：修改",
            failSummary = "公告：修改失败：#{#safeError}")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid NoticeUpdateParam req) {
        noticeService.update(req);
        return ApiResponse.ok();
    }
}
