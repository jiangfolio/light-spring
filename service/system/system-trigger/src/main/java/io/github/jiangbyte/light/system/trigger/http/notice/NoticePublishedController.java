package io.github.jiangbyte.light.system.trigger.http.notice;

import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.domain.notice.model.entity.NoticeEntity;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.infrastructure.mybatis.pagination.PageRecords;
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
public class NoticePublishedController implements INoticePublishedApi {

    private final INoticePublishedCase noticePublishedCase;

    /**
     * 公告-已发布公告详情。
     */
    @Override
    @GetMapping("/detail")
    public ApiResponse<NoticeResult> detail(NoticeDetailParam query) {
        return ApiResponse.ok(toPublishedInfo(noticePublishedCase.publishedDetail(query.getId())));
    }

    /**
     * 公告-已发布公告分页。
     */
    @Override
    @GetMapping("/page")
    public ApiResponse<Page<NoticeResult>> page(
            NoticePublishedPageParam query, Page<NoticeResult> page) {
        Page<NoticeEntity> source =
                noticePublishedCase.publishedPage(
                        page,
                        query.getSide(),
                        query.getTitle(),
                        query.getType());
        return ApiResponse.ok(PageRecords.map(source, this::toPublishedInfo));
    }

    private NoticeResult toPublishedInfo(NoticeEntity notice) {
        NoticeResult item = BeanUtil.toBean(notice, NoticeResult.class);
        item.setCreatedBy(null);
        item.setUpdatedBy(null);
        return item;
    }
}
