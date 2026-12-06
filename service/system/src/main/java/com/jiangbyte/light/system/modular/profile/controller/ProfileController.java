package com.jiangbyte.light.system.modular.profile.controller;

import com.jiangbyte.light.common.response.ApiResponse;
import com.jiangbyte.light.system.modular.profile.dto.ProfileDtos.ProfileMeResp;
import com.jiangbyte.light.system.modular.profile.dto.ProfileDtos.ProfileUpdateReq;
import com.jiangbyte.light.system.modular.profile.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 个人中心接口。 */
@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
public class ProfileController {

  private final ProfileService profileService;

  /** 个人中心-当前用户信息。 */
  @GetMapping("/me")
  public ApiResponse<ProfileMeResp> me() {
    return ApiResponse.ok(profileService.me());
  }

  /** 个人中心-更新（昵称）。 */
  @PostMapping("/update")
  public ApiResponse<Void> update(@RequestBody @Valid ProfileUpdateReq req) {
    profileService.update(req);
    return ApiResponse.ok();
  }
}
