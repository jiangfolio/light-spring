package io.github.jiangbyte.light.system.modular.user.controller;

import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.modular.user.param.UserResourcesParam;
import io.github.jiangbyte.light.system.modular.user.result.UserResourcesResult;
import io.github.jiangbyte.light.system.modular.user.service.UserResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户资源树接口。
 *
 * <p>自助菜单/权限接口：登录即可（服务内强制仅限本人），不加按钮权限门禁，否则无 system:user:resources 的内置角色登录会被 403（对齐 gozero
 * UserResources）。
 */
@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserResourceController {

    private final UserResourceService userResourceService;

    /**
     * 用户-用户资源树（user_id 缺省取当前登录人；仅允许查询本人）。
     */
    @GetMapping("/resources")
    public ApiResponse<UserResourcesResult> resources(UserResourcesParam query) {
        return ApiResponse.ok(userResourceService.resources(query));
    }
}
