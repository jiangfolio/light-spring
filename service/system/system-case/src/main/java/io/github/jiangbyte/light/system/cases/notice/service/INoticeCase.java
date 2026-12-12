package io.github.jiangbyte.light.system.cases.notice.service;

import io.github.jiangbyte.light.system.domain.notice.model.entity.NoticeEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

/**
 * 通知公告管理用例（薄用例：直接委托领域服务）。
 */
public interface INoticeCase {

    /** 创建公告（草稿态），返回新公告 ID。 */
    long create(
            String title, String content, String type, String side, String sort, String remark);

    /** 删除公告。 */
    void delete(List<String> ids);

    /** 公告详情。 */
    NoticeEntity detail(String id);

    /** 管理端公告分页。 */
    PageResult<NoticeEntity> page(
            String page,
            String pageSize,
            String side,
            String title,
            String type,
            String status);

    /** 更新公告。 */
    void update(
            String id,
            String title,
            String content,
            String type,
            String status,
            String side,
            String sort,
            String remark);
}
