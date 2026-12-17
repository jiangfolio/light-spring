package io.github.jiangbyte.light.system.modular.notice.controller;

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
public class NoticePublishedController {

    private final NoticePublishedService noticePublishedService;

    /**
     * 公告-已发布公告详情。
     */
    @GetMapping("/detail")
    public ApiResponse<NoticeResult> detail(NoticeDetailParam query) {
        return ApiResponse.ok(noticePublishedService.detail(query));
    }

    /**
     * 公告-已发布公告分页。
     */
    @GetMapping("/page")
    public ApiResponse<Page<NoticeResult>> page(NoticePublishedPageParam query, Page<NoticeResult> page) {
        return ApiResponse.ok(noticePublishedService.page(page, query));
    }
}
