package com.jiangbyte.light.system.modular.user.controller;

import com.jiangbyte.light.common.response.ApiResponse;
import com.jiangbyte.light.system.modular.user.dto.UserDtos.UserAvatarUpdateReq;
import com.jiangbyte.light.system.modular.user.service.UserAvatarService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 用户头像接口：GET 公开读流（二进制，非 JSON 包络）；POST 更新 object_key。 */
@RestController
@RequestMapping("/api/v1/user/avatar")
@RequiredArgsConstructor
public class UserAvatarController {

  private final UserAvatarService userAvatarService;

  /** 获取用户头像（公开，直接回二进制流；异常时走 JSON 包络）。 */
  @GetMapping
  public ResponseEntity<byte[]> avatar(@RequestParam("id") String id) {
    return userAvatarService.avatar(id);
  }

  /** 更新用户头像（当前登录人）。 */
  @PostMapping("/update")
  public ApiResponse<Void> update(@RequestBody @Valid UserAvatarUpdateReq req) {
    userAvatarService.update(req);
    return ApiResponse.ok();
  }
}
