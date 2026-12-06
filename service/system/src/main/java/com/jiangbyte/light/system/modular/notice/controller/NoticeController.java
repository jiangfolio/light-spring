package com.jiangbyte.light.system.modular.notice.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.jiangbyte.light.common.page.PageResult;
import com.jiangbyte.light.common.response.ApiResponse;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdResp;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdsReq;
import com.jiangbyte.light.system.core.perm.Perm;
import com.jiangbyte.light.system.modular.notice.dto.NoticeDtos.NoticeCreateReq;
import com.jiangbyte.light.system.modular.notice.dto.NoticeDtos.NoticeDetailQuery;
import com.jiangbyte.light.system.modular.notice.dto.NoticeDtos.NoticeInfo;
import com.jiangbyte.light.system.modular.notice.dto.NoticeDtos.NoticePageQuery;
import com.jiangbyte.light.system.modular.notice.dto.NoticeDtos.NoticeUpdateReq;
import com.jiangbyte.light.system.modular.notice.service.NoticeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 通知公告管理接口。 */
@RestController
@RequestMapping("/api/v1/notice")
@RequiredArgsConstructor
public class NoticeController {

  private final NoticeService noticeService;

  /** 公告-创建。 */
  @SaCheckPermission(Perm.SYSTEM_NOTICE_CREATE)
  @PostMapping("/create")
  public ApiResponse<IdResp> create(@RequestBody @Valid NoticeCreateReq req) {
    return ApiResponse.ok(noticeService.create(req));
  }

  /** 公告-删除。 */
  @SaCheckPermission(Perm.SYSTEM_NOTICE_DELETE)
  @PostMapping("/delete")
  public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
    noticeService.delete(req);
    return ApiResponse.ok();
  }

  /** 公告-详情。 */
  @SaCheckPermission(Perm.SYSTEM_NOTICE_DETAIL)
  @GetMapping("/detail")
  public ApiResponse<NoticeInfo> detail(NoticeDetailQuery query) {
    return ApiResponse.ok(noticeService.detail(query));
  }

  /** 公告-分页列表。 */
  @SaCheckPermission(Perm.SYSTEM_NOTICE_PAGE)
  @GetMapping("/page")
  public ApiResponse<PageResult<NoticeInfo>> page(NoticePageQuery query) {
    return ApiResponse.ok(noticeService.page(query));
  }

  /** 公告-更新。 */
  @SaCheckPermission(Perm.SYSTEM_NOTICE_UPDATE)
  @PostMapping("/update")
  public ApiResponse<Void> update(@RequestBody @Valid NoticeUpdateReq req) {
    noticeService.update(req);
    return ApiResponse.ok();
  }
}
