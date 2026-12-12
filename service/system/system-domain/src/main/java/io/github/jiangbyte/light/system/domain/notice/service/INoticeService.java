package io.github.jiangbyte.light.system.domain.notice.service;

import io.github.jiangbyte.light.system.domain.notice.model.entity.NoticeEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

/**
 * 通知公告领域服务：枚举与文本规则，以及公告维护/已发布视图用例。
 */
public interface INoticeService {

    void assertType(int type);

    void assertSide(String side);

    void assertStatus(int status);

    void validateText(String title, String content, String remark);

    void validateTextPartial(String title, String content, String remark);

    /** 创建公告（草稿态），返回新公告 ID。 */
    long create(
            String title, String content, String type, String side, String sort, String remark);

    /** 删除公告（去重、单次上限 100）。 */
    void delete(List<String> ids);

    /** 公告详情（缺失 404）。 */
    NoticeEntity detail(String id);

    /** 管理端公告分页（全状态；side 缺省 admin）。 */
    PageResult<NoticeEntity> page(
            String page,
            String pageSize,
            String side,
            String title,
            String type,
            String status);

    /** 更新公告（null 不覆盖；状态流转补/清发布时间）。 */
    void update(
            String id,
            String title,
            String content,
            String type,
            String status,
            String side,
            String sort,
            String remark);

    /** 已发布公告详情（非已发布按不存在处理；屏蔽操作人 ID）。 */
    NoticeEntity publishedDetail(String id);

    /** 已发布公告分页（固定 status=1；屏蔽操作人 ID）。 */
    PageResult<NoticeEntity> publishedPage(
            String page, String pageSize, String side, String title, String type);
}
