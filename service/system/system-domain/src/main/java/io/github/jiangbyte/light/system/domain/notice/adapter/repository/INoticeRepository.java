package io.github.jiangbyte.light.system.domain.notice.adapter.repository;

import io.github.jiangbyte.light.system.domain.notice.model.entity.NoticeEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知公告仓储端口。
 */
public interface INoticeRepository {

    long save(NoticeEntity notice);

    NoticeEntity findById(long id);

    List<NoticeEntity> findByIds(List<Long> ids);

    void deleteByIds(List<Long> ids);

    PageResult<NoticeEntity> pageAdmin(
            long page, long pageSize, String side, String title, Integer type, Integer status);

    PageResult<NoticeEntity> pagePublished(
            long page, long pageSize, String side, String title, Integer type);

    void updateBasic(
            long id,
            String title,
            String content,
            Integer type,
            String side,
            Integer sort,
            String remark,
            long operator);

    void updateStatus(
            long id, int status, LocalDateTime publishAt, boolean clearPublishAt, long operator);
}
