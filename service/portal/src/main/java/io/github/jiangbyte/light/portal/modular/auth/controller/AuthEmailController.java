package io.github.jiangbyte.light.portal.modular.auth.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.portal.modular.auth.param.BindEmailConfirmParam;
import io.github.jiangbyte.light.portal.modular.auth.param.BindEmailSendParam;
import io.github.jiangbyte.light.portal.modular.auth.param.SendEmailCodeParam;
import io.github.jiangbyte.light.portal.modular.auth.service.AuthEmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 门户邮箱验证码接口。
 */
@RestController
@RequestMapping("/api/v1/auth/email")
@RequiredArgsConstructor
public class AuthEmailController {

    private final AuthEmailService authEmailService;

    /**
     * POST /api/v1/auth/email/send/code：发送邮箱登录验证码（无需登录）。
     */
    @SaIgnore
    @PostMapping("/send/code")
    public ApiResponse<Void> sendCode(@RequestBody SendEmailCodeParam req) {
        authEmailService.sendLoginCode(req);
        return ApiResponse.ok();
    }

    /**
     * POST /api/v1/auth/email/bind/send/code：绑定邮箱-发送验证码。
     */
    @SaCheckLogin(type = "portal")
    @PostMapping("/bind/send/code")
    public ApiResponse<Void> bindSendCode(@RequestBody BindEmailSendParam req) {
        authEmailService.sendBindCode(req);
        return ApiResponse.ok();
    }

    /**
     * POST /api/v1/auth/email/bind/confirm：绑定邮箱-确认。
     */
    @SaCheckLogin(type = "portal")
    @PostMapping("/bind/confirm")
    public ApiResponse<Void> bindConfirm(@RequestBody BindEmailConfirmParam req) {
        authEmailService.confirmBind(req);
        return ApiResponse.ok();
    }
}
