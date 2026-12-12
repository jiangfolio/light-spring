package io.github.jiangbyte.light.system.modular.notice.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.audit.AuditSummary;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.page.PageQuery;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.IdResp;
import io.github.jiangbyte.light.common.response.IdsReq;
import io.github.jiangbyte.light.common.util.IdUtil;
import io.github.jiangbyte.light.system.modular.notice.convert.NoticeConvert;
import io.github.jiangbyte.light.system.modular.notice.dto.NoticeCreateReq;
import io.github.jiangbyte.light.system.modular.notice.dto.NoticeDetailQuery;
import io.github.jiangbyte.light.system.modular.notice.dto.NoticeInfo;
import io.github.jiangbyte.light.system.modular.notice.dto.NoticePageQuery;
import io.github.jiangbyte.light.system.modular.notice.dto.NoticeUpdateReq;
import io.github.jiangbyte.light.system.modular.notice.entity.SysNotice;
import io.github.jiangbyte.light.system.modular.notice.mapper.SysNoticeMapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 通知公告管理：草稿维护与发布流转。
 */
@Service
@RequiredArgsConstructor
public class NoticeService {

    private static final Set<String> SIDES = Set.of("admin", "portal");
    private static final Set<Integer> TYPES = Set.of(1, 2);

    /**
     * 状态：0草稿 1已发布。
     */
    private static final int STATUS_DRAFT = 0;

    private static final int STATUS_PUBLISHED = 1;

    /**
     * 文本上限（字符/码点，对齐 gozero：标题 200、正文 20000、备注 255）。
     */
    private static final int MAX_TITLE = 200;

    private static final int MAX_CONTENT = 20000;

    private static final int MAX_REMARK = 255;

    private final SysNoticeMapper noticeMapper;
    private final NoticeConvert noticeConvert;

    /**
     * 创建公告：默认草稿态；文本归一化并限长。
     */
    public IdResp create(NoticeCreateReq req) {
        // 1. 校验类型与端侧枚举
        int type = IdUtil.toInt(req.getType(), "type", 0);
        assertType(type);
        String side = req.getSide().trim();
        assertSide(side);
        // 2. 文本归一化并限长
        String title = StrUtil.trimToEmpty(req.getTitle());
        String content = StrUtil.trimToEmpty(req.getContent());
        String remark = StrUtil.trimToEmpty(req.getRemark());
        validateText(title, content, remark);
        // 3. 落库（草稿态）
        long operator = CurrentUser.userId();
        SysNotice notice = new SysNotice();
        notice.setTitle(title);
        notice.setContent(content);
        notice.setType(type);
        notice.setStatus(STATUS_DRAFT);
        notice.setSide(side);
        notice.setSort(IdUtil.toInt(req.getSort(), "sort", 0));
        notice.setRemark(remark);
        notice.setCreatedBy(operator);
        notice.setUpdatedBy(operator);
        noticeMapper.insert(notice);
        AuditSummary.set("创建公告「" + title + "」");
        return IdResp.of(notice.getId());
    }

    /**
     * 删除公告（去重、上限 100）。
     */
    public void delete(IdsReq req) {
        // 1. 去重 + 上限校验（对齐 gozero，超过直接拒绝）
        List<Long> ids =
                new ArrayList<>(new LinkedHashSet<>(IdUtil.parseIds(req.getIds(), Integer.MAX_VALUE)));
        if (ids.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        if (ids.size() > 100) {
            throw BizException.badRequest("单次最多处理 100 条");
        }
        // 2. 校验存在性
        List<SysNotice> notices = new ArrayList<>();
        for (int i = 0; i < ids.size(); i += 500) {
            notices.addAll(noticeMapper.selectByIds(ids.subList(i, Math.min(i + 500, ids.size()))));
        }
        if (notices.size() != ids.size()) {
            throw BizException.of(404, "公告不存在");
        }
        // 3. 分批删除
        for (int i = 0; i < ids.size(); i += 500) {
            noticeMapper.deleteByIds(ids.subList(i, Math.min(i + 500, ids.size())));
        }
        AuditSummary.set("删除公告");
    }

    /**
     * 公告详情。
     */
    public NoticeInfo detail(NoticeDetailQuery query) {
        long id = IdUtil.requireLong(query.getId(), "id");
        SysNotice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw BizException.of(404, "公告不存在");
        }
        return noticeConvert.toInfo(notice);
    }

    /**
     * 管理端公告分页（全状态；side 缺省 admin；type/status 枚举校验）。
     */
    public PageResult<NoticeInfo> page(NoticePageQuery query) {
        // 1. 解析分页参数与枚举
        var page = PageQuery.of(query.getPage(), query.getPage_size());
        String side = StrUtil.blankToDefault(StrUtil.trimToEmpty(query.getSide()), "admin");
        Integer type = null;
        if (StrUtil.isNotBlank(query.getType())) {
            int t = IdUtil.toInt(query.getType(), "type", 1);
            assertType(t);
            type = t;
        }
        Integer status = null;
        if (StrUtil.isNotBlank(query.getStatus())) {
            int s = IdUtil.toInt(query.getStatus(), "status", 0);
            assertStatus(s);
            status = s;
        }
        // 2. 组装过滤条件（side 恒过滤；排序 sort 升序 + 发布时间倒序 + 创建倒序）
        LambdaQueryWrapper<SysNotice> wrapper =
                new LambdaQueryWrapper<SysNotice>()
                        .eq(SysNotice::getSide, side)
                        .like(StrUtil.isNotBlank(query.getTitle()), SysNotice::getTitle, query.getTitle())
                        .eq(type != null, SysNotice::getType, type)
                        .eq(status != null, SysNotice::getStatus, status)
                        .orderByAsc(SysNotice::getSort)
                        .orderByDesc(SysNotice::getPublishAt)
                        .orderByDesc(SysNotice::getCreatedAt);
        Page<SysNotice> result =
                noticeMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(noticeConvert::toInfo).toList(),
                page.page(),
                page.pageSize(),
                result.getTotal());
    }

    /**
     * 更新公告：先校验全部字段再落库（避免非法状态部分写入）；草稿回流清空发布时间。
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(NoticeUpdateReq req) {
        // 1. 存在性校验
        long id = IdUtil.requireLong(req.getId(), "id");
        SysNotice exist = noticeMapper.selectById(id);
        if (exist == null) {
            throw BizException.of(404, "公告不存在");
        }
        // 2. 先校验全部枚举与文本（不做任何写入）
        Integer type = null;
        if (StrUtil.isNotBlank(req.getType())) {
            int t = IdUtil.toInt(req.getType(), "type", 0);
            assertType(t);
            type = t;
        }
        String side = null;
        if (StrUtil.isNotBlank(req.getSide())) {
            side = req.getSide().trim();
            assertSide(side);
        }
        Integer status = null;
        if (StrUtil.isNotBlank(req.getStatus())) {
            int s = IdUtil.toInt(req.getStatus(), "status", 0);
            assertStatus(s);
            status = s;
        }
        String title = req.getTitle() == null ? null : StrUtil.trimToEmpty(req.getTitle());
        String content = req.getContent() == null ? null : StrUtil.trimToEmpty(req.getContent());
        String remark = req.getRemark() == null ? null : StrUtil.trimToEmpty(req.getRemark());
        validateTextPartial(title, content, remark);
        // 3. 单次更新主体字段（null 不覆盖）
        SysNotice patch = new SysNotice();
        patch.setId(id);
        patch.setTitle(title);
        patch.setContent(content);
        patch.setType(type);
        patch.setSide(side);
        patch.setSort(StrUtil.isBlank(req.getSort()) ? null : IdUtil.toInt(req.getSort(), "sort", 0));
        patch.setRemark(remark);
        patch.setUpdatedBy(CurrentUser.userId());
        noticeMapper.updateById(patch);
        // 4. 状态流转：草稿→已发布补发布时间；回到草稿清空发布时间（对齐 gozero）
        if (status != null) {
            LambdaUpdateWrapper<SysNotice> statusUpdate =
                    new LambdaUpdateWrapper<SysNotice>()
                            .eq(SysNotice::getId, id)
                            .set(SysNotice::getStatus, status)
                            .set(SysNotice::getUpdatedBy, CurrentUser.userId());
            if (status == STATUS_PUBLISHED && exist.getStatus() != STATUS_PUBLISHED) {
                statusUpdate.set(SysNotice::getPublishAt, LocalDateTime.now());
            } else if (status == STATUS_DRAFT) {
                statusUpdate.set(SysNotice::getPublishAt, null);
            }
            noticeMapper.update(null, statusUpdate);
        }
        String finalTitle = title != null ? title : StrUtil.blankToDefault(exist.getTitle(), "");
        AuditSummary.set("更新公告「" + finalTitle + "」");
    }

    /**
     * SysNotice → NoticeInfo（notice.published 复用）。
     */
    public NoticeInfo toInfo(SysNotice notice) {
        return noticeConvert.toInfo(notice);
    }

    /**
     * 已发布视图转换：屏蔽操作人 ID（对齐 gozero ToPublishedNoticeInfo，防止公开视图泄露管理员）。
     */
    public NoticeInfo toPublishedInfo(SysNotice notice) {
        NoticeInfo info = noticeConvert.toInfo(notice);
        info.setCreatedBy("");
        info.setUpdatedBy("");
        return info;
    }

    private void validateText(String title, String content, String remark) {
        if (StrUtil.isBlank(title)) {
            throw BizException.badRequest("标题不能为空");
        }
        validateTextPartial(title, content, remark);
    }

    private void validateTextPartial(String title, String content, String remark) {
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

    private static int codePointCount(String value) {
        return value == null ? 0 : value.codePointCount(0, value.length());
    }

    private void assertType(int type) {
        if (!TYPES.contains(type)) {
            throw BizException.badRequest("公告类型仅支持 1通知 2公告");
        }
    }

    private void assertSide(String side) {
        if (!SIDES.contains(side)) {
            throw BizException.badRequest("端侧仅支持 admin/portal");
        }
    }

    private void assertStatus(int status) {
        if (status != STATUS_DRAFT && status != STATUS_PUBLISHED) {
            throw BizException.badRequest("状态仅支持 0草稿 1已发布");
        }
    }
}
