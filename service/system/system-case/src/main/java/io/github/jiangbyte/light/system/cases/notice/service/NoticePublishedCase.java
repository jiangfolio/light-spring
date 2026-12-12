package io.github.jiangbyte.light.system.cases.notice.service;

import io.github.jiangbyte.light.system.domain.notice.model.entity.NoticeEntity;
import io.github.jiangbyte.light.system.domain.notice.service.INoticeService;
import io.github.jiangbyte.light.types.page.PageResult;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 已发布公告用例：直接委托领域服务。
 */
@Service
@RequiredArgsConstructor
public class NoticePublishedCase implements INoticePublishedCase {

    private final INoticeService noticeService;

    @Override
    public NoticeEntity publishedDetail(String id) {
        return noticeService.publishedDetail(id);
    }

    @Override
    public PageResult<NoticeEntity> publishedPage(
            String page, String pageSize, String side, String title, String type) {
        return noticeService.publishedPage(page, pageSize, side, title, type);
    }
}
