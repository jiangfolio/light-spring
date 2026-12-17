package io.github.jiangbyte.light.portal.trigger.http.profile;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.types.response.ApiResponse;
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

/**
 * 门户个人中心接口。
 */
@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
@SaCheckLogin(type = "portal")
public class ProfileManageController implements IProfileManageApi {

    private final IProfileManageCase profileManageCase;

    /**
     * GET /api/v1/profile/me：当前用户信息。
     */
    @Override
    @GetMapping("/me")
    public ApiResponse<MeResult> me() {
        return ApiResponse.ok(BeanUtil.toBean(profileManageCase.me(), MeResult.class));
    }

    /**
     * POST /api/v1/profile/update：更新昵称。
     */
    @Override
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody ProfileUpdateParam req) {
        profileManageCase.update(req == null ? null : req.getNickname());
        return ApiResponse.ok();
    }
}
