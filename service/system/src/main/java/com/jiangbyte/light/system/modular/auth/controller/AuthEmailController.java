package com.jiangbyte.light.system.modular.auth.controller;

import com.jiangbyte.light.common.response.ApiResponse;
import com.jiangbyte.light.system.modular.auth.dto.AuthDtos.BindEmailConfirmReq;
import com.jiangbyte.light.system.modular.auth.dto.AuthDtos.BindEmailSendReq;
import com.jiangbyte.light.system.modular.auth.dto.AuthDtos.SendEmailCodeReq;
import com.jiangbyte.light.system.modular.auth.service.AuthEmailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 邮箱相关接口：登录验证码（公开）与绑定邮箱流程。 */
@RestController
@RequestMapping("/api/v1/auth/email")
@RequiredArgsConstructor
public class AuthEmailController {

  private final AuthEmailService authEmailService;

  /** 绑定邮箱-确认。 */
  @PostMapping("/bind/confirm")
  public ApiResponse<Void> bindConfirm(@RequestBody @Valid BindEmailConfirmReq req) {
    authEmailService.bindConfirm(req);
    return ApiResponse.ok();
  }

  /** 绑定邮箱-发送验证码。 */
  @PostMapping("/bind/send/code")
  public ApiResponse<Void> bindSendCode(@RequestBody @Valid BindEmailSendReq req) {
    authEmailService.sendBindCode(req);
    return ApiResponse.ok();
  }

  /** 发送邮箱登录验证码（公开）。 */
  @PostMapping("/send/code")
  public ApiResponse<Void> sendCode(@RequestBody @Valid SendEmailCodeReq req) {
    authEmailService.sendLoginCode(req);
    return ApiResponse.ok();
  }
}
