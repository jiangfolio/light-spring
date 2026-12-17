package io.github.jiangbyte.light.portal.trigger.http.profile;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.portal.api.profile.IProfileAvatarApi;
import io.github.jiangbyte.light.portal.api.profile.param.ProfileAvatarUpdateParam;
import io.github.jiangbyte.light.portal.cases.profile.service.IProfileAvatarCase;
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
 * 门户头像接口。
 */
@RestController
@RequestMapping("/api/v1/profile/avatar")
@RequiredArgsConstructor
public class ProfileAvatarController implements IProfileAvatarApi {

    private final IProfileAvatarCase profileAvatarCase;

    /**
     * GET /api/v1/profile/avatar：获取头像二进制流（内联展示，无需登录，不走 JSON 包络）。
     */
    @Override
    @SaIgnore
    @GetMapping
    public ResponseEntity<Resource> get(@RequestParam(name = "id") String id) {
        return profileAvatarCase.get(id);
    }

    /**
     * POST /api/v1/profile/avatar/update：更新头像 object_key。
     */
    @Override
    @SaCheckLogin(type = "portal")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody ProfileAvatarUpdateParam req) {
        profileAvatarCase.update(req);
        return ApiResponse.ok();
    }
}
