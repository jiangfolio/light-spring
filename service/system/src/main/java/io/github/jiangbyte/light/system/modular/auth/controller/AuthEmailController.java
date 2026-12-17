package io.github.jiangbyte.light.system.modular.auth.controller;

import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.modular.auth.param.BindEmailConfirmParam;
import io.github.jiangbyte.light.system.modular.auth.param.BindEmailSendParam;
import io.github.jiangbyte.light.system.modular.auth.param.SendEmailCodeParam;
import io.github.jiangbyte.light.system.modular.auth.service.AuthEmailService;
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
public class AuthEmailController {

    private final AuthEmailService authEmailService;

    /**
     * 绑定邮箱-确认。
     */
    @PostMapping("/bind/confirm")
    public ApiResponse<Void> bindConfirm(@RequestBody @Valid BindEmailConfirmParam req) {
        authEmailService.bindConfirm(req);
        return ApiResponse.ok();
    }

    /**
     * 绑定邮箱-发送验证码。
     */
    @PostMapping("/bind/send/code")
    public ApiResponse<Void> bindSendCode(@RequestBody @Valid BindEmailSendParam req) {
        authEmailService.sendBindCode(req);
        return ApiResponse.ok();
    }

    /**
     * 发送邮箱登录验证码（公开）。
     */
    @PostMapping("/send/code")
    public ApiResponse<Void> sendCode(@RequestBody @Valid SendEmailCodeParam req) {
        authEmailService.sendLoginCode(req);
        return ApiResponse.ok();
    }
}
