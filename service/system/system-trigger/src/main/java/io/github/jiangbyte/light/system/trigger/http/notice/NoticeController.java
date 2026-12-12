package io.github.jiangbyte.light.system.trigger.http.notice;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.api.notice.INoticeApi;
import io.github.jiangbyte.light.system.api.notice.dto.NoticeCreateReq;
import io.github.jiangbyte.light.system.api.notice.dto.NoticeDetailQuery;
import io.github.jiangbyte.light.system.api.notice.dto.NoticeInfo;
import io.github.jiangbyte.light.system.api.notice.dto.NoticePageQuery;
import io.github.jiangbyte.light.system.api.notice.dto.NoticeUpdateReq;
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
    private final NoticeConvert noticeConvert;

    /**
     * 公告-创建。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_CREATE, type = "system")
    @PostMapping("/create")
    public ApiResponse<IdResp> create(@RequestBody @Valid NoticeCreateReq req) {
        return ApiResponse.ok(
                IdResp.of(
                        noticeCase.create(
                                req.getTitle(),
                                req.getContent(),
                                req.getType(),
                                req.getSide(),
                                req.getSort(),
                                req.getRemark())));
    }

    /**
     * 公告-删除。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
        noticeCase.delete(req.getIds());
        return ApiResponse.ok();
    }

    /**
     * 公告-详情。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<NoticeInfo> detail(NoticeDetailQuery query) {
        return ApiResponse.ok(noticeConvert.toInfo(noticeCase.detail(query.getId())));
    }

    /**
     * 公告-分页列表。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<NoticeInfo>> page(NoticePageQuery query) {
        return ApiResponse.ok(
                noticeConvert.toInfoPage(
                        noticeCase.page(
                                query.getPage(),
                                query.getPage_size(),
                                query.getSide(),
                                query.getTitle(),
                                query.getType(),
                                query.getStatus())));
    }

    /**
     * 公告-更新。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid NoticeUpdateReq req) {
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
