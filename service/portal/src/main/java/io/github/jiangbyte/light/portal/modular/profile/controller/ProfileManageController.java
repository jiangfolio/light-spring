package io.github.jiangbyte.light.portal.modular.profile.controller;

import io.github.jiangbyte.light.common.auth.LoginTypes;
import io.github.jiangbyte.light.common.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckLogin;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.portal.modular.profile.result.MeResult;
import io.github.jiangbyte.light.portal.modular.profile.param.ProfileUpdateParam;
import io.github.jiangbyte.light.portal.modular.profile.service.ProfileManageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 门户个人中心接口。
 */
@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
@SaCheckLogin(type = LoginTypes.PORTAL)
@AuditLog(module = "个人中心")
public class ProfileManageController {

    private final ProfileManageService profileManageService;

    /**
     * GET /api/v1/profile/me：当前用户信息。
     */
    @AuditLog(
            module = "个人中心",
            name = "me",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "个人中心：me",
            failSummary = "个人中心：me失败：#{#safeError}")
    @GetMapping("/me")
    public ApiResponse<MeResult> me() {
        return ApiResponse.ok(profileManageService.me());
    }

    /**
     * POST /api/v1/profile/update：更新昵称。
     */
    @AuditLog(
            module = "个人中心",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "个人中心：修改",
            failSummary = "个人中心：修改失败：#{#safeError}")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody ProfileUpdateParam req) {
        profileManageService.update(req);
        return ApiResponse.ok();
    }
}
