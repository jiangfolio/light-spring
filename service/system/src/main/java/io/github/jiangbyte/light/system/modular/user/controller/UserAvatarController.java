package io.github.jiangbyte.light.system.modular.user.controller;

import io.github.jiangbyte.light.common.audit.AuditLog;

import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.modular.user.param.UserAvatarUpdateParam;
import io.github.jiangbyte.light.system.modular.user.service.UserAvatarService;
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

/**
 * 用户头像接口：GET 公开读流（二进制，非 JSON 包络）；POST 更新 object_key。
 */
@RestController
@RequestMapping("/api/v1/user/avatar")
@RequiredArgsConstructor
@AuditLog(module = "用户")
public class UserAvatarController {

    private final UserAvatarService userAvatarService;

    /**
     * 获取用户头像（公开，直接回流式文件；异常时走 JSON 包络）。
     */
    @AuditLog(
            module = "用户",
            name = "avatar",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "用户：avatar",
            failSummary = "用户：avatar失败：#{#safeError}")
    @GetMapping
    public ResponseEntity<Resource> avatar(@RequestParam("id") String id) {
        return userAvatarService.avatar(id);
    }

    /**
     * 更新用户头像（当前登录人）。
     */
    @AuditLog(
            module = "用户",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "用户：修改",
            failSummary = "用户：修改失败：#{#safeError}")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid UserAvatarUpdateParam req) {
        userAvatarService.update(req);
        return ApiResponse.ok();
    }
}
