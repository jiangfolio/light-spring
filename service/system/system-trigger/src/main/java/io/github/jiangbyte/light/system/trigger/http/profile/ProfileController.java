package io.github.jiangbyte.light.system.trigger.http.profile;

import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.api.profile.IProfileApi;
import io.github.jiangbyte.light.system.api.profile.result.ProfileMeResult;
import io.github.jiangbyte.light.system.api.profile.param.ProfileUpdateParam;
import io.github.jiangbyte.light.system.cases.profile.service.IProfileCase;
import io.github.jiangbyte.light.types.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 个人中心接口。
 */
@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
public class ProfileController implements IProfileApi {

    private final IProfileCase profileCase;

    /**
     * 个人中心-当前用户信息。
     */
    @Override
    @GetMapping("/me")
    public ApiResponse<ProfileMeResult> me() {
        return ApiResponse.ok(BeanUtil.toBean(profileCase.me(), ProfileMeResult.class));
    }

    /**
     * 个人中心-更新（昵称）。
     */
    @Override
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid ProfileUpdateParam req) {
        profileCase.update(req.getNickname());
        return ApiResponse.ok();
    }
}
