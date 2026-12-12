package io.github.jiangbyte.light.system.api.notice;

import io.github.jiangbyte.light.system.api.notice.dto.NoticeDetailQuery;
import io.github.jiangbyte.light.system.api.notice.dto.NoticeInfo;
import io.github.jiangbyte.light.system.api.notice.dto.NoticePublishedPageQuery;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 已发布公告 HTTP 契约（登录即可读，无管理权限）。
 */
public interface INoticePublishedApi {

    /**
     * 公告-已发布公告详情。
     */
    ApiResponse<NoticeInfo> detail(NoticeDetailQuery query);

    /**
     * 公告-已发布公告分页。
     */
    ApiResponse<PageResult<NoticeInfo>> page(NoticePublishedPageQuery query);
}
