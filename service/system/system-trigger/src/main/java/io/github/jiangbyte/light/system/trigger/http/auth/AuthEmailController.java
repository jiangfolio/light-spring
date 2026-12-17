package io.github.jiangbyte.light.system.trigger.http.auth;

import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.api.auth.IAuthEmailApi;
import io.github.jiangbyte.light.system.api.auth.param.BindEmailConfirmParam;
import io.github.jiangbyte.light.system.api.auth.param.BindEmailSendParam;
import io.github.jiangbyte.light.system.api.auth.param.SendEmailCodeParam;
import io.github.jiangbyte.light.system.cases.auth.service.IAuthEmailCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 邮箱相关接口：登录验证码（公开）与绑定邮箱流程。
 */
@RestController
@RequestMapping("/api/v1/auth/email")
@RequiredArgsConstructor
public class AuthEmailController implements IAuthEmailApi {

    private final IAuthEmailCase authEmailCase;

    /**
     * 绑定邮箱-确认。
     */
    @Override
    @PostMapping("/bind/confirm")
    public ApiResponse<Void> bindConfirm(@RequestBody @Valid BindEmailConfirmParam req) {
        authEmailCase.bindConfirm(req);
        return ApiResponse.ok();
    }

    /**
     * 绑定邮箱-发送验证码。
     */
    @Override
    @PostMapping("/bind/send/code")
    public ApiResponse<Void> bindSendCode(@RequestBody @Valid BindEmailSendParam req) {
        authEmailCase.sendBindCode(req);
        return ApiResponse.ok();
    }

    /**
     * 发送邮箱登录验证码（公开）。
     */
    @Override
    @PostMapping("/send/code")
    public ApiResponse<Void> sendCode(@RequestBody @Valid SendEmailCodeParam req) {
        authEmailCase.sendLoginCode(req);
        return ApiResponse.ok();
    }
}
