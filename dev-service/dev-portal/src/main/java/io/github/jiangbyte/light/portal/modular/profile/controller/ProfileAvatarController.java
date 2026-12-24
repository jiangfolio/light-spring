package io.github.jiangbyte.light.portal.modular.profile.controller;

import io.github.jiangbyte.light.common.core.LoginTypes;
import io.github.jiangbyte.light.common.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.common.core.response.Result;
import io.github.jiangbyte.light.portal.modular.profile.param.ProfileAvatarUpdateParam;
import io.github.jiangbyte.light.portal.modular.profile.service.ProfileAvatarService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.github.jiangbyte.light.common.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

/**
 * 门户头像接口。
 */
@Tag(name = "门户头像接口")
@RestController
@RequestMapping("/api/v1/profile/avatar")
@RequiredArgsConstructor
@AuditLog(module = "个人中心")
public class ProfileAvatarController {

    private final ProfileAvatarService profileAvatarService;

    /**
     * GET /api/v1/profile/avatar：获取头像二进制流（内联展示，无需登录，不走 JSON 包络）。
     */
    @SaIgnore
    @AuditLog(
            module = "个人中心",
            name = "get",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "个人中心：get",
            failSummary = "个人中心：get失败：#{#safeError}")
    @Operation(summary = "获取头像二进制流（内联展示，无需登录，不走 JSON 包络）")
    @GetMapping
    public ResponseEntity<Resource> get(@Parameter(description = "主键；JSON 为数字字符串") @RequestParam(name = "id") Long id) {
        return profileAvatarService.get(id);
    }

    /**
     * POST /api/v1/profile/avatar/update：更新头像 object_key。
     */
    @SaCheckLogin(type = LoginTypes.PORTAL)
    @AuditLog(
            module = "个人中心",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "个人中心：修改",
            failSummary = "个人中心：修改失败：#{#safeError}")
    @Operation(summary = "更新头像 object_key")
    @NoRepeat
    @PostMapping("/update")
    public Result<Void> update(@RequestBody ProfileAvatarUpdateParam req) {
        profileAvatarService.update(req);
        return Result.success();
    }
}
