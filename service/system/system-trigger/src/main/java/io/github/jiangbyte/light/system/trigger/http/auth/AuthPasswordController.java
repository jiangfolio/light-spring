package io.github.jiangbyte.light.system.trigger.http.auth;

import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.api.auth.IAuthPasswordApi;
import io.github.jiangbyte.light.system.api.auth.dto.ChangePasswordReq;
import io.github.jiangbyte.light.system.api.auth.dto.ForgotResetReq;
import io.github.jiangbyte.light.system.api.auth.dto.ForgotSendCodeReq;
import io.github.jiangbyte.light.system.cases.auth.service.IAuthPasswordCase;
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
public class AuthPasswordController implements IAuthPasswordApi {

    private final IAuthPasswordCase authPasswordCase;

    /**
     * 修改密码。
     */
    @Override
    @PostMapping("/change")
    public ApiResponse<Void> change(@RequestBody @Valid ChangePasswordReq req) {
        authPasswordCase.change(req);
        return ApiResponse.ok();
    }

    /**
     * 忘记密码-重置（公开）。
     */
    @Override
    @PostMapping("/forgot/reset")
    public ApiResponse<Void> forgotReset(@RequestBody @Valid ForgotResetReq req) {
        authPasswordCase.forgotReset(req);
        return ApiResponse.ok();
    }

    /**
     * 忘记密码-发送验证码（公开）。
     */
    @Override
    @PostMapping("/forgot/send/code")
    public ApiResponse<Void> forgotSendCode(@RequestBody @Valid ForgotSendCodeReq req) {
        authPasswordCase.forgotSendCode(req);
        return ApiResponse.ok();
    }
}
