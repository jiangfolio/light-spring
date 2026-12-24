package io.github.jiangbyte.light.system.modular.notice.controller;

import io.github.jiangbyte.light.common.core.response.IdParam;

import io.github.jiangbyte.light.common.core.audit.AuditLog;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.core.response.Result;
import io.github.jiangbyte.light.system.modular.notice.result.NoticeResult;
import io.github.jiangbyte.light.system.modular.notice.param.NoticePublishedPageParam;
import io.github.jiangbyte.light.system.modular.notice.service.NoticePublishedService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 已发布公告接口（登录即可读，无管理权限）。
 */
@Tag(name = "已发布公告接口（登录即可读，无管理权限）")
@RestController
@RequestMapping("/api/v1/notice/published")
@RequiredArgsConstructor
@AuditLog(module = "公告")
public class NoticePublishedController {

    private final NoticePublishedService noticePublishedService;

    /**
     * 公告-已发布公告详情。
     */
    @AuditLog(
            module = "公告",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "公告：查询详情",
            failSummary = "公告：查询详情失败：#{#safeError}")
    @Operation(summary = "公告-已发布公告详情")
    @GetMapping("/detail")
    public Result<NoticeResult> detail(IdParam query) {
        return Result.success(noticePublishedService.detail(query));
    }

    /**
     * 公告-已发布公告分页。
     */
    @AuditLog(
            module = "公告",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "公告：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "公告：分页查询失败：#{#safeError}")
    @Operation(summary = "公告-已发布公告分页")
    @GetMapping("/page")
    public Result<Page<NoticeResult>> page(NoticePublishedPageParam query, Page<NoticeResult> page) {
        return Result.success(noticePublishedService.page(page, query));
    }
}
