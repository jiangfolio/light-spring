package io.github.jiangbyte.light.system.trigger.http.user;

import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.system.api.user.IUserResourceApi;
import io.github.jiangbyte.light.system.api.user.param.UserResourcesParam;
import io.github.jiangbyte.light.system.api.user.result.UserResourcesResult;
import io.github.jiangbyte.light.system.cases.user.service.IUserResourceCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 用户资源树接口。
 *
 * <p>自助菜单/权限接口：登录即可（服务内强制仅限本人），不加按钮权限门禁，否则无 system:user:resources 的内置角色登录会被 403（
 * UserResources）。
 */
@Tag(name = "用户资源树接口")
@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
@AuditLog(module = "用户")
public class UserResourceController implements IUserResourceApi {

    private final IUserResourceCase userResourceCase;

    /**
     * 用户-用户资源树（user_id 缺省取当前登录人；仅允许查询本人）。
     */
    @Override
    @AuditLog(
            module = "用户",
            name = "resources",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "用户：resources",
            failSummary = "用户：resources失败：#{#safeError}")
    @Operation(summary = "用户-用户资源树（user_id 缺省取当前登录人；仅允许查询本人）")
    @GetMapping("/resources")
    public Result<UserResourcesResult> resources(UserResourcesParam query) {
        return Result.success(userResourceCase.resources(query));
    }
}
