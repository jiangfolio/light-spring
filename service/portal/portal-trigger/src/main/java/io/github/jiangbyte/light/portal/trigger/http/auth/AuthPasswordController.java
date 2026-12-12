package io.github.jiangbyte.light.portal.trigger.http.auth;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.portal.api.auth.IAuthPasswordApi;
import io.github.jiangbyte.light.portal.api.auth.dto.ChangePasswordReq;
import io.github.jiangbyte.light.portal.api.auth.dto.ForgotResetReq;
import io.github.jiangbyte.light.portal.api.auth.dto.ForgotSendCodeReq;
import io.github.jiangbyte.light.portal.cases.auth.service.IAuthPasswordCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 门户密码接口。
 */
@RestController
@RequestMapping("/api/v1/auth/password")
@RequiredArgsConstructor
public class AuthPasswordController implements IAuthPasswordApi {

    private final IAuthPasswordCase authPasswordCase;

    /**
     * POST /api/v1/auth/password/change：修改密码。
     */
    @SaCheckLogin(type = "portal")
    @Override
    @PostMapping("/change")
    public ApiResponse<Void> change(@RequestBody ChangePasswordReq req) {
        authPasswordCase.change(req);
        return ApiResponse.ok();
    }

    /**
     * POST /api/v1/auth/password/forgot/send/code：忘记密码-发送重置链接（无需登录）。
     */
    @SaIgnore
    @Override
    @PostMapping("/forgot/send/code")
    public ApiResponse<Void> forgotSendCode(@RequestBody ForgotSendCodeReq req) {
        authPasswordCase.forgotSendCode(req);
        return ApiResponse.ok();
    }

    /**
     * POST /api/v1/auth/password/forgot/reset：忘记密码-凭令牌重置（无需登录）。
     */
    @SaIgnore
    @Override
    @PostMapping("/forgot/reset")
    public ApiResponse<Void> forgotReset(@RequestBody ForgotResetReq req) {
        authPasswordCase.forgotReset(req);
        return ApiResponse.ok();
    }
}
