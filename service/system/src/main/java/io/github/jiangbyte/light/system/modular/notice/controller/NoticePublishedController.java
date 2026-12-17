package io.github.jiangbyte.light.system.modular.notice.controller;

import io.github.jiangbyte.light.common.audit.AuditLog;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.modular.notice.param.NoticeDetailParam;
import io.github.jiangbyte.light.system.modular.notice.result.NoticeResult;
import io.github.jiangbyte.light.system.modular.notice.param.NoticePublishedPageParam;
import io.github.jiangbyte.light.system.modular.notice.service.NoticePublishedService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 已发布公告接口（登录即可读，无管理权限）。
 */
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
    @GetMapping("/detail")
    public ApiResponse<NoticeResult> detail(NoticeDetailParam query) {
        return ApiResponse.ok(noticePublishedService.detail(query));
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
    @GetMapping("/page")
    public ApiResponse<Page<NoticeResult>> page(NoticePublishedPageParam query, Page<NoticeResult> page) {
        return ApiResponse.ok(noticePublishedService.page(page, query));
    }
}
