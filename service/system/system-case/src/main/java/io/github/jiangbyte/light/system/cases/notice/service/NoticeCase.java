package io.github.jiangbyte.light.system.cases.notice.service;

import io.github.jiangbyte.light.system.domain.notice.model.entity.NoticeEntity;
import io.github.jiangbyte.light.system.domain.notice.service.INoticeService;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 通知公告管理用例：直接委托领域服务。
 */
@Service
@RequiredArgsConstructor
public class NoticeCase implements INoticeCase {

    private final INoticeService noticeService;

    @Override
    public long create(
            String title, String content, String type, String side, String sort, String remark) {
        return noticeService.create(title, content, type, side, sort, remark);
    }

    @Override
    public void delete(List<String> ids) {
        noticeService.delete(ids);
    }

    @Override
    public NoticeEntity detail(String id) {
        return noticeService.detail(id);
    }

    @Override
    public PageResult<NoticeEntity> page(
            String page,
            String pageSize,
            String side,
            String title,
            String type,
            String status) {
        return noticeService.page(page, pageSize, side, title, type, status);
    }

    @Override
    public void update(
            String id,
            String title,
            String content,
            String type,
            String status,
            String side,
            String sort,
            String remark) {
        noticeService.update(id, title, content, type, status, side, sort, remark);
    }
}
