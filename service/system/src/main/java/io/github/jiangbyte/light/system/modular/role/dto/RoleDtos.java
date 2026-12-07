package io.github.jiangbyte.light.system.modular.role.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.time.LocalDateTime;
import lombok.Data;

/** 角色域契约：管理、角色资源绑定。 */
public final class RoleDtos {

  private RoleDtos() {}

  /** 角色创建入参。 */
  @Data
  public static class RoleCreateReq {
    @NotBlank(message = "角色名称不能为空")
    private String name;

    @NotBlank(message = "角色编码不能为空")
    private String code;

    /** 数据范围：1本人 2本部门 3本部门及以下 4指定部门 5全局 */
    private String dataScope;

    private List<String> orgIds;
    private String remark;
    private String status;
  }

  /** 角色更新入参（仅更新传入字段）。 */
  @Data
  public static class RoleUpdateReq {
    @NotBlank(message = "id 不能为空")
    private String id;

    private String name;
    private String code;
    private String dataScope;
    private List<String> orgIds;
    private String remark;
    private String status;
  }

  /** 角色绑定/解绑资源入参。 */
  @Data
  public static class RoleBindResourcesReq {
    @NotBlank(message = "role_id 不能为空")
    private String roleId;

    @NotEmpty(message = "resource_ids 不能为空")
    private List<String> resourceIds;
  }

  /** 角色详情查询。 */
  @Data
  public static class RoleDetailQuery {
    private String id;
  }

  /** 角色分页查询。 */
  @Data
  public static class RolePageQuery {
    private String page;
    private String page_size;
    private String name;
    private String code;
    private String status;
  }

  /** 角色行。 */
  @Data
  public static class RoleItem {
    private String id;
    private String name;
    private String code;
    private String dataScope;
    private List<String> orgIds;
    private List<String> resourceIds;
    private String remark;
    private String status;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
  }
}
