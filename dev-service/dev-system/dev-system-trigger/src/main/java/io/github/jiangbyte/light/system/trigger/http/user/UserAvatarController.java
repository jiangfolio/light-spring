package io.github.jiangbyte.light.system.trigger.http.user;

import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.system.api.user.IUserAvatarApi;
import io.github.jiangbyte.light.system.api.user.param.UserAvatarUpdateParam;
import io.github.jiangbyte.light.system.cases.user.service.IUserAvatarCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.github.jiangbyte.light.shared.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

/**
 * 用户头像接口：GET 公开读流（二进制，非 JSON 包络）；POST 更新 object_key。
 */
@Tag(name = "用户头像接口：GET 公开读流（二进制，非 JSON 包络）；POST 更新 object_key")
@RestController
@RequestMapping("/api/v1/user/avatar")
@RequiredArgsConstructor
@AuditLog(module = "用户")
public class UserAvatarController implements IUserAvatarApi {

    private final IUserAvatarCase userAvatarCase;

    /**
     * 获取用户头像（公开，直接回流式文件；异常时走 JSON 包络）。
     */
    @Override
    @AuditLog(
            module = "用户",
            name = "avatar",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "用户：avatar",
            failSummary = "用户：avatar失败：#{#safeError}")
    @Operation(summary = "获取用户头像（公开，直接回流式文件；异常时走 JSON 包络）")
    @GetMapping
    public ResponseEntity<Resource> avatar(@Parameter(description = "主键；JSON 为数字字符串") @RequestParam("id") String id) {
        return userAvatarCase.avatar(id);
    }

    /**
     * 更新用户头像（当前登录人）。
     */
    @Override
    @AuditLog(
            module = "用户",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "用户：修改",
            failSummary = "用户：修改失败：#{#safeError}")
    @Operation(summary = "更新用户头像（当前登录人）")
    @NoRepeat
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Valid UserAvatarUpdateParam req) {
        userAvatarCase.update(req);
        return Result.success();
    }
}
