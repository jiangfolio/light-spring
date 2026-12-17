package io.github.jiangbyte.light.system.api.notice;

import io.github.jiangbyte.light.system.api.notice.param.NoticeCreateParam;
import io.github.jiangbyte.light.system.api.notice.param.NoticeDetailParam;
import io.github.jiangbyte.light.system.api.notice.result.NoticeResult;
import io.github.jiangbyte.light.system.api.notice.param.NoticePageParam;
import io.github.jiangbyte.light.system.api.notice.param.NoticeUpdateParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdsParam;

/**
 * 通知公告管理 HTTP 契约。
 */
public interface INoticeApi {

    /**
     * 公告-创建。
     */
    ApiResponse<Void> create(NoticeCreateParam req);

    /**
     * 公告-删除。
     */
    ApiResponse<Void> delete(IdsParam req);

    /**
     * 公告-详情。
     */
    ApiResponse<NoticeResult> detail(NoticeDetailParam query);

    /**
     * 公告-分页列表。
     */
    ApiResponse<Page<NoticeResult>> page(NoticePageParam query, Page<NoticeResult> page);

    /**
     * 公告-更新。
     */
    ApiResponse<Void> update(NoticeUpdateParam req);
}
