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
            String title, String content, String type, String side, Integer sort, String remark);

    /** 删除公告。 */
    void delete(List<Long> ids);

    /** 公告详情。 */
    NoticeEntity detail(Long id);

    /** 管理端公告分页。 */
    PageResult<NoticeEntity> page(
            Long page,
            Long pageSize,
            String side,
            String title,
            String type,
            Integer status);

    /** 更新公告。 */
    void update(
            Long id,
            String title,
            String content,
            String type,
            Integer status,
            String side,
            Integer sort,
            String remark);
}