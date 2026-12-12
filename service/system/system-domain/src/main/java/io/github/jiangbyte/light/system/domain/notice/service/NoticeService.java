package io.github.jiangbyte.light.system.domain.notice.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.domain.notice.adapter.repository.INoticeRepository;
import io.github.jiangbyte.light.system.domain.notice.model.entity.NoticeEntity;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAuditPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.types.page.PageQuery;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.util.IdUtil;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 通知公告领域服务实现：枚举/文本规则与公告维护、发布视图用例。
 */
@Service
@RequiredArgsConstructor
public class NoticeService implements INoticeService {

    private static final Set<String> SIDES = Set.of("admin", "portal");
    private static final Set<Integer> TYPES = Set.of(1, 2);

    private static final int STATUS_DRAFT = 0;
    private static final int STATUS_PUBLISHED = 1;

    private static final int MAX_TITLE = 200;
    private static final int MAX_CONTENT = 20000;
    private static final int MAX_REMARK = 255;

    private final INoticeRepository repository;
    private final IAuditPort audit;
    private final ICurrentUserPort currentUser;

    @Override
    public void assertType(int type) {
        if (!TYPES.contains(type)) {
            throw BizException.badRequest("公告类型仅支持 1通知 2公告");
        }
    }

    @Override
    public void assertSide(String side) {
        if (!SIDES.contains(side)) {
            throw BizException.badRequest("端侧仅支持 admin/portal");
        }
    }

    @Override
    public void assertStatus(int status) {
        if (status != STATUS_DRAFT && status != STATUS_PUBLISHED) {
            throw BizException.badRequest("状态仅支持 0草稿 1已发布");
        }
    }

    @Override
    public void validateText(String title, String content, String remark) {
        if (StrUtil.isBlank(title)) {
            throw BizException.badRequest("标题不能为空");
        }
        validateTextPartial(title, content, remark);
    }

    @Override
    public void validateTextPartial(String title, String content, String remark) {
        if (title != null && codePointCount(title) > MAX_TITLE) {
            throw BizException.badRequest("标题过长");
        }
        if (content != null && codePointCount(content) > MAX_CONTENT) {
            throw BizException.badRequest("正文过长");
        }
        if (remark != null && codePointCount(remark) > MAX_REMARK) {
            throw BizException.badRequest("备注过长");
        }
    }

    @Override
    public long create(
            String title, String content, String type, String side, String sort, String remark) {
        // 1. 校验类型与端侧枚举
        int typeValue = IdUtil.toInt(type, "type", 0);
        assertType(typeValue);
        String sideValue = side.trim();
        assertSide(sideValue);
        // 2. 文本归一化并限长
        String titleValue = StrUtil.trimToEmpty(title);
        String contentValue = StrUtil.trimToEmpty(content);
        String remarkValue = StrUtil.trimToEmpty(remark);
        validateText(titleValue, contentValue, remarkValue);
        // 3. 落库（草稿态）
        long operator = currentUser.userId();
        NoticeEntity notice = new NoticeEntity();
        notice.setTitle(titleValue);
        notice.setContent(contentValue);
        notice.setType(typeValue);
        notice.setStatus(STATUS_DRAFT);
        notice.setSide(sideValue);
        notice.setSort(IdUtil.toInt(sort, "sort", 0));
        notice.setRemark(remarkValue);
        notice.setCreatedBy(operator);
        notice.setUpdatedBy(operator);
        long id = repository.save(notice);
        audit.setSummary("创建公告「" + titleValue + "」");
        return id;
    }

    @Override
    public void delete(List<String> rawIds) {
        // 1. 去重 + 上限校验
        List<Long> ids =
                new ArrayList<>(new LinkedHashSet<>(IdUtil.parseIds(rawIds, Integer.MAX_VALUE)));
        if (ids.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        if (ids.size() > 100) {
            throw BizException.badRequest("单次最多处理 100 条");
        }
        // 2. 校验存在性
        if (repository.findByIds(ids).size() != ids.size()) {
            throw BizException.of(404, "公告不存在");
        }
        // 3. 分批删除
        repository.deleteByIds(ids);
        audit.setSummary("删除公告");
    }

    @Override
    public NoticeEntity detail(String id) {
        long idValue = IdUtil.requireLong(id, "id");
        NoticeEntity notice = repository.findById(idValue);
        if (notice == null) {
            throw BizException.of(404, "公告不存在");
        }
        return notice;
    }

    @Override
    public PageResult<NoticeEntity> page(
            String page,
            String pageSize,
            String side,
            String title,
            String type,
            String status) {
        // 1. 解析分页参数与枚举
        PageQuery.ResolvedPage resolved = PageQuery.of(page, pageSize);
        String sideValue = StrUtil.blankToDefault(StrUtil.trimToEmpty(side), "admin");
        Integer typeValue = null;
        if (StrUtil.isNotBlank(type)) {
            int t = IdUtil.toInt(type, "type", 1);
            assertType(t);
            typeValue = t;
        }
        Integer statusValue = null;
        if (StrUtil.isNotBlank(status)) {
            int s = IdUtil.toInt(status, "status", 0);
            assertStatus(s);
            statusValue = s;
        }
        // 2. 查询
        PageResult<NoticeEntity> result =
                repository.pageAdmin(
                        resolved.page(), resolved.pageSize(), sideValue, title, typeValue,
                        statusValue);
        return PageResult.of(
                result.getItems(),
                resolved.page(),
                resolved.pageSize(),
                Long.parseLong(result.getTotal()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(
            String id,
            String title,
            String content,
            String type,
            String status,
            String side,
            String sort,
            String remark) {
        // 1. 存在性校验
        long idValue = IdUtil.requireLong(id, "id");
        NoticeEntity exist = repository.findById(idValue);
        if (exist == null) {
            throw BizException.of(404, "公告不存在");
        }
        // 2. 先校验全部枚举与文本（不做任何写入）
        Integer typeValue = null;
        if (StrUtil.isNotBlank(type)) {
            int t = IdUtil.toInt(type, "type", 0);
            assertType(t);
            typeValue = t;
        }
        String sideValue = null;
        if (StrUtil.isNotBlank(side)) {
            sideValue = side.trim();
            assertSide(sideValue);
        }
        Integer statusValue = null;
        if (StrUtil.isNotBlank(status)) {
            int s = IdUtil.toInt(status, "status", 0);
            assertStatus(s);
            statusValue = s;
        }
        String titleValue = title == null ? null : StrUtil.trimToEmpty(title);
        String contentValue = content == null ? null : StrUtil.trimToEmpty(content);
        String remarkValue = remark == null ? null : StrUtil.trimToEmpty(remark);
        validateTextPartial(titleValue, contentValue, remarkValue);
        // 3. 单次更新主体字段（null 不覆盖）
        long operator = currentUser.userId();
        Integer sortValue = StrUtil.isBlank(sort) ? null : IdUtil.toInt(sort, "sort", 0);
        repository.updateBasic(
                idValue,
                titleValue,
                contentValue,
                typeValue,
                sideValue,
                sortValue,
                remarkValue,
                operator);
        // 4. 状态流转：草稿→已发布补发布时间；回到草稿清空发布时间
        if (statusValue != null) {
            LocalDateTime publishAt = null;
            boolean clear = false;
            if (statusValue == STATUS_PUBLISHED && exist.getStatus() != STATUS_PUBLISHED) {
                publishAt = LocalDateTime.now();
            } else if (statusValue == STATUS_DRAFT) {
                clear = true;
            }
            repository.updateStatus(idValue, statusValue, publishAt, clear, operator);
        }
        String finalTitle =
                titleValue != null ? titleValue : StrUtil.blankToDefault(exist.getTitle(), "");
        audit.setSummary("更新公告「" + finalTitle + "」");
    }

    @Override
    public NoticeEntity publishedDetail(String id) {
        // 1. 取公告并校验为已发布
        long idValue = IdUtil.requireLong(id, "id");
        NoticeEntity notice = repository.findById(idValue);
        if (notice == null || notice.getStatus() == null || notice.getStatus() != 1) {
            throw BizException.of(404, "公告不存在");
        }
        return hideOperators(notice);
    }

    @Override
    public PageResult<NoticeEntity> publishedPage(
            String page, String pageSize, String side, String title, String type) {
        // 1. 解析分页参数
        PageQuery.ResolvedPage resolved = PageQuery.of(page, pageSize);
        // 2. side 缺省 admin，type 枚举校验
        String sideValue = StrUtil.blankToDefault(StrUtil.trimToEmpty(side), "admin");
        Integer typeValue = null;
        if (StrUtil.isNotBlank(type)) {
            int t = IdUtil.toInt(type, "type", 1);
            if (t != 1 && t != 2) {
                throw BizException.badRequest("类型无效");
            }
            typeValue = t;
        }
        // 3. 查询并屏蔽操作人
        PageResult<NoticeEntity> result =
                repository.pagePublished(
                        resolved.page(), resolved.pageSize(), sideValue, title, typeValue);
        return PageResult.of(
                result.getItems().stream().map(NoticeService::hideOperators).toList(),
                resolved.page(),
                resolved.pageSize(),
                Long.parseLong(result.getTotal()));
    }

    /**
     * 已发布视图：屏蔽操作人 ID，防止公开视图泄露管理员。
     */
    private static NoticeEntity hideOperators(NoticeEntity notice) {
        notice.setCreatedBy(null);
        notice.setUpdatedBy(null);
        return notice;
    }

    private static int codePointCount(String value) {
        return value == null ? 0 : value.codePointCount(0, value.length());
    }
}
