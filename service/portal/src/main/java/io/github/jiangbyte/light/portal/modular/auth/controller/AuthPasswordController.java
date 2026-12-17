package io.github.jiangbyte.light.portal.modular.auth.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.portal.modular.auth.param.ChangePasswordParam;
import io.github.jiangbyte.light.portal.modular.auth.param.ForgotResetParam;
import io.github.jiangbyte.light.portal.modular.auth.param.ForgotSendCodeParam;
import io.github.jiangbyte.light.portal.modular.auth.service.AuthPasswordService;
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
public class AuthPasswordController {

    private final AuthPasswordService authPasswordService;

    /**
     * POST /api/v1/auth/password/change：修改密码。
     */
    @SaCheckLogin(type = "portal")
    @PostMapping("/change")
    public ApiResponse<Void> change(@RequestBody ChangePasswordParam req) {
        authPasswordService.change(req);
        return ApiResponse.ok();
    }

    /**
     * POST /api/v1/auth/password/forgot/send/code：忘记密码-发送重置链接（无需登录）。
     */
    @SaIgnore
    @PostMapping("/forgot/send/code")
    public ApiResponse<Void> forgotSendCode(@RequestBody ForgotSendCodeParam req) {
        authPasswordService.forgotSendCode(req);
        return ApiResponse.ok();
    }

    /**
     * POST /api/v1/auth/password/forgot/reset：忘记密码-凭令牌重置（无需登录）。
     */
    @SaIgnore
    @PostMapping("/forgot/reset")
    public ApiResponse<Void> forgotReset(@RequestBody ForgotResetParam req) {
        authPasswordService.forgotReset(req);
        return ApiResponse.ok();
    }
}
