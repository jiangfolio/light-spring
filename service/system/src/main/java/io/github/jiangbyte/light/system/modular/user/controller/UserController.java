package io.github.jiangbyte.light.system.modular.user.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.response.IdResp;
import io.github.jiangbyte.light.common.response.IdsReq;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.user.dto.UserDtos.UserCreateReq;
import io.github.jiangbyte.light.system.modular.user.dto.UserDtos.UserDetailQuery;
import io.github.jiangbyte.light.system.modular.user.dto.UserDtos.UserItem;
import io.github.jiangbyte.light.system.modular.user.dto.UserDtos.UserPageQuery;
import io.github.jiangbyte.light.system.modular.user.dto.UserDtos.UserUnlockReq;
import io.github.jiangbyte.light.system.modular.user.dto.UserDtos.UserUpdateReq;
import io.github.jiangbyte.light.system.modular.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 系统用户管理接口。 */
@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

  private final UserService userService;

  /** 用户-创建。 */
  @SaCheckPermission(Perm.SYSTEM_USER_CREATE)
  @PostMapping("/create")
  public ApiResponse<IdResp> create(@RequestBody @Valid UserCreateReq req) {
    return ApiResponse.ok(userService.create(req));
  }

  /** 用户-删除（需二次确认）。 */
  @SaCheckPermission(Perm.SYSTEM_USER_DELETE)
  @PostMapping("/delete")
  public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
    userService.delete(req);
    return ApiResponse.ok();
  }

  /** 用户-详情。 */
  @SaCheckPermission(Perm.SYSTEM_USER_DETAIL)
  @GetMapping("/detail")
  public ApiResponse<UserItem> detail(UserDetailQuery query) {
    return ApiResponse.ok(userService.detail(query));
  }

  /** 用户-分页列表。 */
  @SaCheckPermission(Perm.SYSTEM_USER_PAGE)
  @GetMapping("/page")
  public ApiResponse<PageResult<UserItem>> page(UserPageQuery query) {
    return ApiResponse.ok(userService.page(query));
  }

  /** 用户-解锁。 */
  @SaCheckPermission(Perm.SYSTEM_USER_UNLOCK)
  @PostMapping("/unlock")
  public ApiResponse<Void> unlock(@RequestBody @Valid UserUnlockReq req) {
    userService.unlock(req);
    return ApiResponse.ok();
  }

  /** 用户-更新。 */
  @SaCheckPermission(Perm.SYSTEM_USER_UPDATE)
  @PostMapping("/update")
  public ApiResponse<Void> update(@RequestBody @Valid UserUpdateReq req) {
    userService.update(req);
    return ApiResponse.ok();
  }
}
