package io.github.jiangbyte.light.system.modular.org.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/** 组织域契约：分页 / 树 / 详情与增改。 */
public final class OrgDtos {

  private OrgDtos() {}

  /** 组织创建入参。 */
  @Data
  public static class OrgCreateReq {
    private String parentId;

    @NotBlank(message = "组织名称不能为空")
    private String name;

    @NotBlank(message = "组织编码不能为空")
    private String code;

    private String sort;
    private String status;
  }

  /** 组织更新入参（仅更新传入字段）。 */
  @Data
  public static class OrgUpdateReq {
    @NotBlank(message = "id 不能为空")
    private String id;

    private String parentId;
    private String name;
    private String code;
    private String sort;
    private String status;
  }

  /** 组织详情查询（query 绑定，字段名与入参一致）。 */
  @Data
  public static class OrgDetailQuery {
    private String id;
  }

  /** 组织分页查询。 */
  @Data
  public static class OrgPageQuery {
    private String page;
    private String page_size;
    private String name;
    private String code;
    private String status;
  }

  /** 组织树查询。 */
  @Data
  public static class OrgTreeQuery {
    private String name;
    private String code;
    private String status;
  }

  /** 组织行。 */
  @Data
  public static class OrgItem {
    private String id;
    private String parentId;
    private String name;
    private String code;
    private String sort;
    private String status;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
  }

  /** 组织树节点。 */
  @Data
  public static class OrgNode {
    private String id;
    private String parentId;
    private String name;
    private String code;
    private String sort;
    private String status;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<OrgNode> children;
  }
}
