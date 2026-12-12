package io.github.jiangbyte.light.system.trigger.http.notice;

import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.api.notice.INoticePublishedApi;
import io.github.jiangbyte.light.system.api.notice.dto.NoticeDetailQuery;
import io.github.jiangbyte.light.system.api.notice.dto.NoticeInfo;
import io.github.jiangbyte.light.system.api.notice.dto.NoticePublishedPageQuery;
import io.github.jiangbyte.light.system.cases.notice.service.INoticePublishedCase;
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
public class NoticePublishedController implements INoticePublishedApi {

    private final INoticePublishedCase noticePublishedCase;
    private final NoticeConvert noticeConvert;

    /**
     * 公告-已发布公告详情。
     */
    @Override
    @GetMapping("/detail")
    public ApiResponse<NoticeInfo> detail(NoticeDetailQuery query) {
        return ApiResponse.ok(
                noticeConvert.toPublishedInfo(
                        noticePublishedCase.publishedDetail(query.getId())));
    }

    /**
     * 公告-已发布公告分页。
     */
    @Override
    @GetMapping("/page")
    public ApiResponse<PageResult<NoticeInfo>> page(NoticePublishedPageQuery query) {
        return ApiResponse.ok(
                noticeConvert.toPublishedInfoPage(
                        noticePublishedCase.publishedPage(
                                query.getPage(),
                                query.getPage_size(),
                                query.getSide(),
                                query.getTitle(),
                                query.getType())));
    }
}
