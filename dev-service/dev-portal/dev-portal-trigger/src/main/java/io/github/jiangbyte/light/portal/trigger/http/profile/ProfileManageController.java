package io.github.jiangbyte.light.portal.trigger.http.profile;

import io.github.jiangbyte.light.shared.core.LoginTypes;
import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.portal.api.profile.IProfileManageApi;
import io.github.jiangbyte.light.portal.api.profile.result.MeResult;
import io.github.jiangbyte.light.portal.api.profile.param.ProfileUpdateParam;
import io.github.jiangbyte.light.portal.cases.profile.service.IProfileManageCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.github.jiangbyte.light.shared.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 门户个人中心接口。
 */
@Tag(name = "门户个人中心接口")
@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
@SaCheckLogin(type = LoginTypes.PORTAL)
@AuditLog(module = "个人中心")
public class ProfileManageController implements IProfileManageApi {

    private final IProfileManageCase profileManageCase;

    /**
     * GET /api/v1/profile/me：当前用户信息。
     */
    @Override
    @AuditLog(
            module = "个人中心",
            name = "me",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "个人中心：me",
            failSummary = "个人中心：me失败：#{#safeError}")
    @Operation(summary = "当前用户信息")
    @GetMapping("/me")
    public Result<MeResult> me() {
        return Result.success(BeanUtil.toBean(profileManageCase.me(), MeResult.class));
    }

    /**
     * POST /api/v1/profile/update：更新昵称。
     */
    @Override
    @AuditLog(
            module = "个人中心",
            name = "修改",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "个人中心：修改",
            failSummary = "个人中心：修改失败：#{#safeError}")
    @Operation(summary = "更新昵称")
    @NoRepeat
    @PostMapping("/update")
    public Result<Void> update(@RequestBody ProfileUpdateParam req) {
        profileManageCase.update(req == null ? null : req.getNickname());
        return Result.success();
    }
}
