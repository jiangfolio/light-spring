package com.jiangbyte.light.system.modular.bizuser.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.jiangbyte.light.common.page.PageResult;
import com.jiangbyte.light.common.response.ApiResponse;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdResp;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdsReq;
import com.jiangbyte.light.system.core.perm.Perm;
import com.jiangbyte.light.system.modular.bizuser.dto.BizUserDtos.BizUserCreateReq;
import com.jiangbyte.light.system.modular.bizuser.dto.BizUserDtos.BizUserDetailQuery;
import com.jiangbyte.light.system.modular.bizuser.dto.BizUserDtos.BizUserItem;
import com.jiangbyte.light.system.modular.bizuser.dto.BizUserDtos.BizUserPageQuery;
import com.jiangbyte.light.system.modular.bizuser.dto.BizUserDtos.BizUserUnlockReq;
import com.jiangbyte.light.system.modular.bizuser.dto.BizUserDtos.BizUserUpdateReq;
import com.jiangbyte.light.system.modular.bizuser.service.BizUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 门户用户管理接口。 */
@RestController
@RequestMapping("/api/v1/biz/user")
@RequiredArgsConstructor
public class BizUserController {

  private final BizUserService bizUserService;

  /** 门户用户-创建。 */
  @SaCheckPermission(Perm.BIZ_USER_CREATE)
  @PostMapping("/create")
  public ApiResponse<IdResp> create(@RequestBody @Valid BizUserCreateReq req) {
    return ApiResponse.ok(bizUserService.create(req));
  }

  /** 门户用户-删除。 */
  @SaCheckPermission(Perm.BIZ_USER_DELETE)
  @PostMapping("/delete")
  public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
    bizUserService.delete(req);
    return ApiResponse.ok();
  }

  /** 门户用户-详情。 */
  @SaCheckPermission(Perm.BIZ_USER_DETAIL)
  @GetMapping("/detail")
  public ApiResponse<BizUserItem> detail(BizUserDetailQuery query) {
    return ApiResponse.ok(bizUserService.detail(query));
  }

  /** 门户用户-分页列表。 */
  @SaCheckPermission(Perm.BIZ_USER_PAGE)
  @GetMapping("/page")
  public ApiResponse<PageResult<BizUserItem>> page(BizUserPageQuery query) {
    return ApiResponse.ok(bizUserService.page(query));
  }

  /** 门户用户-解锁。 */
  @SaCheckPermission(Perm.BIZ_USER_UPDATE)
  @PostMapping("/unlock")
  public ApiResponse<Void> unlock(@RequestBody @Valid BizUserUnlockReq req) {
    bizUserService.unlock(req);
    return ApiResponse.ok();
  }

  /** 门户用户-更新。 */
  @SaCheckPermission(Perm.BIZ_USER_UPDATE)
  @PostMapping("/update")
  public ApiResponse<Void> update(@RequestBody @Valid BizUserUpdateReq req) {
    bizUserService.update(req);
    return ApiResponse.ok();
  }
}
