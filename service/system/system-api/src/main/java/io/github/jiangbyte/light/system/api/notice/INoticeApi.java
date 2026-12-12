package io.github.jiangbyte.light.system.api.notice;

import io.github.jiangbyte.light.system.api.notice.dto.NoticeCreateReq;
import io.github.jiangbyte.light.system.api.notice.dto.NoticeDetailQuery;
import io.github.jiangbyte.light.system.api.notice.dto.NoticeInfo;
import io.github.jiangbyte.light.system.api.notice.dto.NoticePageQuery;
import io.github.jiangbyte.light.system.api.notice.dto.NoticeUpdateReq;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;

/**
 * 通知公告管理 HTTP 契约。
 */
public interface INoticeApi {

    /**
     * 公告-创建。
     */
    ApiResponse<IdResp> create(NoticeCreateReq req);

    /**
     * 公告-删除。
     */
    ApiResponse<Void> delete(IdsReq req);

    /**
     * 公告-详情。
     */
    ApiResponse<NoticeInfo> detail(NoticeDetailQuery query);

    /**
     * 公告-分页列表。
     */
    ApiResponse<PageResult<NoticeInfo>> page(NoticePageQuery query);

    /**
     * 公告-更新。
     */
    ApiResponse<Void> update(NoticeUpdateReq req);
}
