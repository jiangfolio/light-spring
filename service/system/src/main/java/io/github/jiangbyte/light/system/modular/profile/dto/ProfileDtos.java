package io.github.jiangbyte.light.system.modular.profile.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import lombok.Data;

/** 个人中心域契约。 */
public final class ProfileDtos {

  private ProfileDtos() {}

  /** 当前用户信息响应。 */
  @Data
  public static class ProfileMeResp {
    private String id;
    private String orgId;
    private String orgName;
    private String username;
    private String nickname;
    private String avatar;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
  }

  /** 个人信息更新入参。 */
  @Data
  public static class ProfileUpdateReq {
    @NotBlank(message = "昵称不能为空")
    private String nickname;
  }
}
