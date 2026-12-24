package io.github.jiangbyte.light.system.modular.profile.controller;

import io.github.jiangbyte.light.common.core.audit.AuditLog;

import io.github.jiangbyte.light.common.core.response.Result;
import io.github.jiangbyte.light.system.modular.profile.result.ProfileMeResult;
import io.github.jiangbyte.light.system.modular.profile.param.ProfileUpdateParam;
import io.github.jiangbyte.light.system.modular.profile.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.github.jiangbyte.light.common.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 个人中心接口。
 */
@Tag(name = "个人中心接口")
@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
@AuditLog(module = "个人中心")
public class ProfileController {

    private final ProfileService profileService;

    /**
     * 个人中心-当前用户信息。
     */
    @AuditLog(
            module = "个人中心",
            name = "me",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "个人中心：me",
            failSummary = "个人中心：me失败：#{#safeError}")
    @Operation(summary = "个人中心-当前用户信息")
    @GetMapping("/me")
    public Result<ProfileMeResult> me() {
        return Result.success(profileService.me());
    }

    /**
     * 个人中心-更新（昵称）。
     */
    @AuditLog(
            module = "个人中心",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "个人中心：修改",
            failSummary = "个人中心：修改失败：#{#safeError}")
    @Operation(summary = "个人中心-更新（昵称）")
    @NoRepeat
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Valid ProfileUpdateParam req) {
        profileService.update(req);
        return Result.success();
    }
}
