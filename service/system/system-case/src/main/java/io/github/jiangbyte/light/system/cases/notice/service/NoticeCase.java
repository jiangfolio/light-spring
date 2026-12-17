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
            String title, String content, String type, String side, Integer sort, String remark) {
        return noticeService.create(title, content, type, side, sort, remark);
    }

    @Override
    public void delete(List<Long> ids) {
        noticeService.delete(ids);
    }

    @Override
    public NoticeEntity detail(Long id) {
        return noticeService.detail(id);
    }

    @Override
    public PageResult<NoticeEntity> page(
            Long page,
            Long pageSize,
            String side,
            String title,
            String type,
            Integer status) {
        return noticeService.page(page, pageSize, side, title, type, status);
    }

    @Override
    public void update(
            Long id,
            String title,
            String content,
            String type,
            Integer status,
            String side,
            Integer sort,
            String remark) {
        noticeService.update(id, title, content, type, status, side, sort, remark);
    }
}