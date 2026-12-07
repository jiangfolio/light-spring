package io.github.jiangbyte.light.system.modular.resource.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 资源域契约：菜单/目录/按钮的增删改查与树。 */
public final class ResourceDtos {

  private ResourceDtos() {}

  /** 资源创建入参。 */
  @Data
  public static class ResourceCreateReq {
    private String parentId;

    @NotBlank(message = "资源名称不能为空")
    private String name;

    /** directory/menu/button */
    @NotBlank(message = "资源类型不能为空")
    private String type;

    private String permCode;
    private String path;
    private String componentPath;
    private String redirect;
    private String routeName;
    private String icon;
    private String hidden;
    private String keepAlive;
    private String affix;
    private String sort;
    private String status;
  }

  /** 资源更新入参（仅更新传入字段）。 */
  @Data
  public static class ResourceUpdateReq {
    @NotBlank(message = "id 不能为空")
    private String id;

    private String parentId;
    private String name;
    private String type;
    private String permCode;
    private String path;
    private String componentPath;
    private String redirect;
    private String routeName;
    private String icon;
    private String hidden;
    private String keepAlive;
    private String affix;
    private String sort;
    private String status;
  }

  /** 资源详情查询。 */
  @Data
  public static class ResourceDetailQuery {
    private String id;
  }

  /** 资源列表查询。 */
  @Data
  public static class ResourceListQuery {
    private String parent_id;
    private String type;
    private String name;
    private String status;
  }

  /** 资源分页查询。 */
  @Data
  public static class ResourcePageQuery {
    private String page;
    private String page_size;
    private String name;
    private String type;
    private String parent_id;
    private String status;
  }

  /** 资源树查询。 */
  @Data
  public static class ResourceTreeQuery {
    private String name;
    private String type;
    private String status;
  }

  /** 资源行。 */
  @Data
  public static class ResourceItem {
    private String id;
    private String parentId;
    private String name;
    private String type;
    private String permCode;
    private String path;
    private String componentPath;
    private String redirect;
    private String routeName;
    private String icon;
    private String hidden;
    private String keepAlive;
    private String affix;
    private String sort;
    private String status;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
  }

  /** 资源树节点（树与用户资源树共用）。 */
  @Data
  @EqualsAndHashCode(callSuper = true)
  public static class ResourceNode extends ResourceItem {
    private List<ResourceNode> children;
  }
}
