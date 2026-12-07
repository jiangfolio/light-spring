package io.github.jiangbyte.light.system.modular.dict.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.time.LocalDateTime;
import lombok.Data;

/** 字典域契约：类型（parent_id=0）与项同表。 */
public final class DictDtos {

  private DictDtos() {}

  /** 按编码查询字典项。 */
  @Data
  public static class DictByCodeQuery {
    private String dict_code;
  }

  /** 按编码查询响应。 */
  @Data
  public static class DictByCodeResp {
    private List<DictByCodeItem> items;
  }

  /** 字典项精简行。 */
  @Data
  public static class DictByCodeItem {
    private String label;
    private String value;
    private String sort;
  }

  /** 字典类型创建入参。 */
  @Data
  public static class DictTypeCreateReq {
    @NotBlank(message = "字典编码不能为空")
    private String dictCode;

    @NotBlank(message = "字典名称不能为空")
    private String label;

    private String sort;
    private String status;
    private String remark;
  }

  /** 字典类型更新入参（编码不可改）。 */
  @Data
  public static class DictTypeUpdateReq {
    @NotBlank(message = "id 不能为空")
    private String id;

    private String label;
    private String sort;
    private String status;
    private String remark;
  }

  /** 字典项创建入参。 */
  @Data
  public static class DictItemCreateReq {
    @NotBlank(message = "parent_id 不能为空")
    private String parentId;

    @NotBlank(message = "项标签不能为空")
    private String label;

    @NotBlank(message = "项取值不能为空")
    private String value;

    private String sort;
    private String status;
    private String remark;
  }

  /** 字典项更新入参。 */
  @Data
  public static class DictItemUpdateReq {
    @NotBlank(message = "id 不能为空")
    private String id;

    private String label;
    private String value;
    private String sort;
    private String status;
    private String remark;
  }

  /** 字典详情查询。 */
  @Data
  public static class DictDetailQuery {
    private String id;
  }

  /** 字典类型分页查询。 */
  @Data
  public static class DictTypePageQuery {
    private String page;
    private String page_size;
    private String dict_code;
    private String label;
    private String status;
  }

  /** 字典项分页查询。 */
  @Data
  public static class DictItemPageQuery {
    private String page;
    private String page_size;
    private String parent_id;
    private String label;
    private String value;
    private String status;
  }

  /** 字典行（类型与项共用）。 */
  @Data
  public static class DictInfo {
    private String id;
    private String parentId;
    private String dictCode;
    private String label;
    private String value;
    private String sort;
    private String status;
    private String remark;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
  }
}
