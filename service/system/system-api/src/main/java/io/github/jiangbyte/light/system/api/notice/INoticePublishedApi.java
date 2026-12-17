package io.github.jiangbyte.light.system.api.notice;

import io.github.jiangbyte.light.system.api.notice.param.NoticeDetailParam;
import io.github.jiangbyte.light.system.api.notice.result.NoticeResult;
import io.github.jiangbyte.light.system.api.notice.param.NoticePublishedPageParam;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 已发布公告 HTTP 契约（登录即可读，无管理权限）。
 */
public interface INoticePublishedApi {

    /**
     * 公告-已发布公告详情。
     */
    ApiResponse<NoticeResult> detail(NoticeDetailParam query);

    /**
     * 公告-已发布公告分页。
     */
    ApiResponse<PageResult<NoticeResult>> page(NoticePublishedPageParam query);
}
