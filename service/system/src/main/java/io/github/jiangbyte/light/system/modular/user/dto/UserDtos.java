package io.github.jiangbyte.light.system.modular.user.dto;

import io.github.jiangbyte.light.system.modular.resource.dto.ResourceDtos;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.time.LocalDateTime;
import lombok.Data;

/** 用户域契约：管理、头像、角色绑定与用户资源。 */
public final class UserDtos {

  private UserDtos() {}

  /** 用户创建入参。 */
  @Data
  public static class UserCreateReq {
    @NotBlank(message = "所属组织不能为空")
    private String orgId;

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    private String nickname;
    private String status;
  }

  /** 用户更新入参（仅更新传入字段）。 */
  @Data
  public static class UserUpdateReq {
    @NotBlank(message = "id 不能为空")
    private String id;

    private String orgId;
    private String nickname;
    private String password;
    private String status;
  }

  /** 用户解锁入参。 */
  @Data
  public static class UserUnlockReq {
    @NotBlank(message = "id 不能为空")
    private String id;
  }

  /** 用户头像更新入参（当前登录人自己的头像）。 */
  @Data
  public static class UserAvatarUpdateReq {
    @NotBlank(message = "avatar 不能为空")
    private String avatar;
  }

  /** 用户绑定/解绑角色入参。 */
  @Data
  public static class UserBindRolesReq {
    @NotBlank(message = "user_id 不能为空")
    private String userId;

    @NotEmpty(message = "role_ids 不能为空")
    private List<String> roleIds;
  }

  /** 用户详情查询。 */
  @Data
  public static class UserDetailQuery {
    private String id;
  }

  /** 用户分页查询。 */
  @Data
  public static class UserPageQuery {
    private String page;
    private String page_size;
    private String username;
    private String org_id;
    private String status;
  }

  /** 用户资源树查询（user_id 缺省取当前登录人）。 */
  @Data
  public static class UserResourcesQuery {
    private String user_id;
  }

  /** 用户行。 */
  @Data
  public static class UserItem {
    private String id;
    private String orgId;
    private String username;
    private String nickname;
    private String avatar;
    private String status;
    private String failCount;
    private LocalDateTime lockedUntil;
    private List<String> roleIds;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
  }

  /** 用户资源树响应。 */
  @Data
  public static class UserResourcesResp {
    private List<ResourceDtos.ResourceNode> resources;
    private List<String> perms;
  }
}
