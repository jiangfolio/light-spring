package io.github.jiangbyte.light.system.trigger.http.notice;

import io.github.jiangbyte.light.infrastructure.security.audit.AuditLog;

import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.domain.notice.model.entity.NoticeEntity;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.api.notice.INoticePublishedApi;
import io.github.jiangbyte.light.system.api.notice.param.NoticeDetailParam;
import io.github.jiangbyte.light.system.api.notice.result.NoticeResult;
import io.github.jiangbyte.light.system.api.notice.param.NoticePublishedPageParam;
import io.github.jiangbyte.light.system.cases.notice.service.INoticePublishedCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 已发布公告接口（登录即可读，无管理权限）。
 */
@RestController
@RequestMapping("/api/v1/notice/published")
@RequiredArgsConstructor
@AuditLog(module = "公告")
public class NoticePublishedController implements INoticePublishedApi {

    private final INoticePublishedCase noticePublishedCase;

    /**
     * 公告-已发布公告详情。
     */
    @Override
    @AuditLog(
            module = "公告",
            name = "查询详情",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "公告：查询详情",
            failSummary = "公告：查询详情失败：#{#safeError}")
    @GetMapping("/detail")
    public ApiResponse<NoticeResult> detail(NoticeDetailParam query) {
        return ApiResponse.ok(toPublishedInfo(noticePublishedCase.publishedDetail(query.getId())));
    }

    /**
     * 公告-已发布公告分页。
     */
    @Override
    @AuditLog(
            module = "公告",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "公告：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "公告：分页查询失败：#{#safeError}")
    @GetMapping("/page")
    public ApiResponse<Page<NoticeResult>> page(
            NoticePublishedPageParam query, Page<NoticeResult> page) {
        Page<NoticeEntity> source =
                noticePublishedCase.publishedPage(
                        page,
                        query.getSide(),
                        query.getTitle(),
                        query.getType());
        Page target = BeanUtil.toBean(source, Page.class);
        target.setRecords(source.getRecords().stream().map(this::toPublishedInfo).toList());
        return ApiResponse.ok(target);
    }

    private NoticeResult toPublishedInfo(NoticeEntity notice) {
        NoticeResult item = BeanUtil.toBean(notice, NoticeResult.class);
        item.setCreatedBy(null);
        item.setUpdatedBy(null);
        return item;
    }
}
