package io.github.jiangbyte.light.system.modular.config.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.time.LocalDateTime;
import lombok.Data;

/** 配置域契约：通用配置页、安全配置页与公开白名单。 */
public final class ConfigDtos {

  private ConfigDtos() {}

  /** 配置详情查询（id / config_key 至少一个）。 */
  @Data
  public static class ConfigDetailQuery {
    private String id;
    private String config_key;
  }

  /** 通用配置分页查询（group_name 仅允许 storage 等非安全分组）。 */
  @Data
  public static class ConfigPageQuery {
    private String page;
    private String page_size;
    private String group_name;
    private String config_key;
    private String status;
  }

  /** 安全配置分页查询。 */
  @Data
  public static class SecurityConfigPageQuery {
    private String page;
    private String page_size;
    private String config_key;
    private String status;
  }

  /** 配置批量更新入参。 */
  @Data
  public static class ConfigUpdateReq {
    @NotEmpty(message = "缺少 items")
    private List<ConfigUpdateItem> items;
  }

  /** 配置更新单元（按 config_key 定位）。 */
  @Data
  public static class ConfigUpdateItem {
    @NotBlank(message = "config_key 不能为空")
    private String configKey;

    @NotBlank(message = "config_value 不能为空")
    private String configValue;
  }

  /** 配置行。 */
  @Data
  public static class ConfigItem {
    private String id;
    private String configKey;
    private String configValue;
    private String valueType;
    private String groupName;
    private String remark;
    private String status;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
  }

  /** 公开配置精简行。 */
  @Data
  public static class ConfigPublicItem {
    private String configKey;
    private String configValue;
    private String valueType;
    private String groupName;
  }

  /** 公开配置响应。 */
  @Data
  public static class ConfigPublicResp {
    private List<ConfigPublicItem> items;
  }
}
