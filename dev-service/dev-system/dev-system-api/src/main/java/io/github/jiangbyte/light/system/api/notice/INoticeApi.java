package io.github.jiangbyte.light.system.api.notice;

import io.github.jiangbyte.light.shared.core.response.IdParam;

import io.github.jiangbyte.light.system.api.notice.param.NoticeCreateParam;
import io.github.jiangbyte.light.system.api.notice.result.NoticeResult;
import io.github.jiangbyte.light.system.api.notice.param.NoticePageParam;
import io.github.jiangbyte.light.system.api.notice.param.NoticeUpdateParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.shared.core.response.IdsParam;

/**
 * 通知公告管理 HTTP 契约。
 */
public interface INoticeApi {

    /**
     * 公告-创建。
     */
    Result<Void> create(NoticeCreateParam req);

    /**
     * 公告-删除。
     */
    Result<Void> delete(IdsParam req);

    /**
     * 公告-详情。
     */
    Result<NoticeResult> detail(IdParam query);

    /**
     * 公告-分页列表。
     */
    Result<Page<NoticeResult>> page(NoticePageParam query, Page<NoticeResult> page);

    /**
     * 公告-更新。
     */
    Result<Void> update(NoticeUpdateParam req);
}
