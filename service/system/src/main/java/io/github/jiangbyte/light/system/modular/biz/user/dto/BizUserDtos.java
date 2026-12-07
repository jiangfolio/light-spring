package io.github.jiangbyte.light.system.modular.biz.user.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import lombok.Data;

/** 门户用户（biz_user）域契约。 */
public final class BizUserDtos {

  private BizUserDtos() {}

  /** 门户用户创建入参。 */
  @Data
  public static class BizUserCreateReq {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    private String nickname;
    private String status;
  }

  /** 门户用户更新入参（仅更新传入字段）。 */
  @Data
  public static class BizUserUpdateReq {
    @NotBlank(message = "id 不能为空")
    private String id;

    private String nickname;
    private String password;
    private String status;
  }

  /** 门户用户解锁入参。 */
  @Data
  public static class BizUserUnlockReq {
    @NotBlank(message = "id 不能为空")
    private String id;
  }

  /** 门户用户详情查询。 */
  @Data
  public static class BizUserDetailQuery {
    private String id;
  }

  /** 门户用户分页查询。 */
  @Data
  public static class BizUserPageQuery {
    private String page;
    private String page_size;
    private String username;
    private String status;
  }

  /** 门户用户行。 */
  @Data
  public static class BizUserItem {
    private String id;
    private String username;
    private String nickname;
    private String status;
    private String failCount;
    private LocalDateTime lockedUntil;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
  }
}
