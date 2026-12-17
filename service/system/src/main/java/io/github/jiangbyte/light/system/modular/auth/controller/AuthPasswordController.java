package io.github.jiangbyte.light.system.modular.auth.controller;

import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.modular.auth.param.ChangePasswordParam;
import io.github.jiangbyte.light.system.modular.auth.param.ForgotResetParam;
import io.github.jiangbyte.light.system.modular.auth.param.ForgotSendCodeParam;
import io.github.jiangbyte.light.system.modular.auth.service.AuthPasswordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 密码接口：修改密码与忘记密码流程。
 */
@RestController
@RequestMapping("/api/v1/auth/password")
@RequiredArgsConstructor
public class AuthPasswordController {

    private final AuthPasswordService authPasswordService;

    /**
     * 修改密码。
     */
    @PostMapping("/change")
    public ApiResponse<Void> change(@RequestBody @Valid ChangePasswordParam req) {
        authPasswordService.change(req);
        return ApiResponse.ok();
    }

    /**
     * 忘记密码-重置（公开）。
     */
    @PostMapping("/forgot/reset")
    public ApiResponse<Void> forgotReset(@RequestBody @Valid ForgotResetParam req) {
        authPasswordService.forgotReset(req);
        return ApiResponse.ok();
    }

    /**
     * 忘记密码-发送验证码（公开）。
     */
    @PostMapping("/forgot/send/code")
    public ApiResponse<Void> forgotSendCode(@RequestBody @Valid ForgotSendCodeParam req) {
        authPasswordService.forgotSendCode(req);
        return ApiResponse.ok();
    }
}
