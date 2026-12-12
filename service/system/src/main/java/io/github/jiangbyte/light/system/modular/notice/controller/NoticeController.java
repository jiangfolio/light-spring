package io.github.jiangbyte.light.system.modular.notice.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.response.IdResp;
import io.github.jiangbyte.light.common.response.IdsReq;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.notice.dto.NoticeCreateReq;
import io.github.jiangbyte.light.system.modular.notice.dto.NoticeDetailQuery;
import io.github.jiangbyte.light.system.modular.notice.dto.NoticeInfo;
import io.github.jiangbyte.light.system.modular.notice.dto.NoticePageQuery;
import io.github.jiangbyte.light.system.modular.notice.dto.NoticeUpdateReq;
import io.github.jiangbyte.light.system.modular.notice.service.NoticeService;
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
public class NoticeController {

    private final NoticeService noticeService;

    /**
     * 公告-创建。
     */
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_CREATE, type = "system")
    @PostMapping("/create")
    public ApiResponse<IdResp> create(@RequestBody @Valid NoticeCreateReq req) {
        return ApiResponse.ok(noticeService.create(req));
    }

    /**
     * 公告-删除。
     */
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
        noticeService.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 公告-详情。
     */
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<NoticeInfo> detail(NoticeDetailQuery query) {
        return ApiResponse.ok(noticeService.detail(query));
    }

    /**
     * 公告-分页列表。
     */
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<NoticeInfo>> page(NoticePageQuery query) {
        return ApiResponse.ok(noticeService.page(query));
    }

    /**
     * 公告-更新。
     */
    @SaCheckPermission(value = Perm.SYSTEM_NOTICE_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid NoticeUpdateReq req) {
        noticeService.update(req);
        return ApiResponse.ok();
    }
}
