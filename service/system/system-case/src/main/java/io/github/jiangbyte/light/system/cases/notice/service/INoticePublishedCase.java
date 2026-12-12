package io.github.jiangbyte.light.system.cases.notice.service;

import io.github.jiangbyte.light.system.domain.notice.model.entity.NoticeEntity;
import io.github.jiangbyte.light.types.page.PageResult;

/**
 * 已发布公告用例（薄用例：直接委托领域服务）。
 */
public interface INoticePublishedCase {

    /** 已发布公告详情。 */
    NoticeEntity publishedDetail(String id);

    /** 已发布公告分页。 */
    PageResult<NoticeEntity> publishedPage(
            String page, String pageSize, String side, String title, String type);
}
