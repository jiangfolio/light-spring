package io.github.jiangbyte.light.system.modular.user.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.user.dto.UserDtos.UserResourcesQuery;
import io.github.jiangbyte.light.system.modular.user.dto.UserDtos.UserResourcesResp;
import io.github.jiangbyte.light.system.modular.user.service.UserResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 用户资源树接口。 */
@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserResourceController {

  private final UserResourceService userResourceService;

  /** 用户-用户资源树（user_id 缺省取当前登录人）。 */
  @SaCheckPermission(Perm.SYSTEM_USER_RESOURCES)
  @GetMapping("/resources")
  public ApiResponse<UserResourcesResp> resources(UserResourcesQuery query) {
    return ApiResponse.ok(userResourceService.resources(query));
  }
}
