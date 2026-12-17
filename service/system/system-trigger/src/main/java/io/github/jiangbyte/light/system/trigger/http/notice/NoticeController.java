package io.github.jiangbyte.light.system.trigger.http.notice;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdsParam;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.api.notice.INoticeApi;
import io.github.jiangbyte.light.system.api.notice.param.NoticeCreateParam;
import io.github.jiangbyte.light.system.api.notice.param.NoticeDetailParam;
import io.github.jiangbyte.light.system.api.notice.result.NoticeResult;
import io.github.jiangbyte.light.system.api.notice.param.NoticePageParam;
import io.github.jiangbyte.light.system.api.notice.param.NoticeUpdateParam;
import io.github.jiangbyte.light.system.cases.notice.service.INoticeCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 通知公告管理接口。
 */
@RestController
@RequestMapping("/api/v1/notice")
@RequiredArgsConstructor
public class NoticeController implements INoticeApi {

    private final INoticeCase noticeCase;

    /**
     * 公告-创建。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_CREATE, type = "system")
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody @Valid NoticeCreateParam req) {
        noticeCase.create(
                req.getTitle(),
                req.getContent(),
                req.getType(),
                req.getSide(),
                req.getSort(),
                req.getRemark());
        return ApiResponse.ok();
    }

    /**
     * 公告-删除。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsParam req) {
        noticeCase.delete(req.getIds());
        return ApiResponse.ok();
    }

    /**
     * 公告-详情。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<NoticeResult> detail(NoticeDetailParam query) {
        return ApiResponse.ok(BeanUtil.toBean(noticeCase.detail(query.getId()), NoticeResult.class));
    }

    /**
     * 公告-分页列表。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<NoticeResult>> page(NoticePageParam query) {
        PageResult<io.github.jiangbyte.light.system.domain.notice.model.entity.NoticeEntity> source =
                noticeCase.page(
                        query.getPage(),
                        query.getPage_size(),
                        query.getSide(),
                        query.getTitle(),
                        query.getType(),
                        query.getStatus());
        return ApiResponse.ok(
                source.withItems(
                        source.getItems().stream()
                                .map(row -> BeanUtil.toBean(row, NoticeResult.class))
                                .toList()));
    }

    /**
     * 公告-更新。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid NoticeUpdateParam req) {
        noticeCase.update(
                req.getId(),
                req.getTitle(),
                req.getContent(),
                req.getType(),
                req.getStatus(),
                req.getSide(),
                req.getSort(),
                req.getRemark());
        return ApiResponse.ok();
    }
}
