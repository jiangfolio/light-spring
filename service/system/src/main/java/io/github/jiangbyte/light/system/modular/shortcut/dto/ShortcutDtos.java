package io.github.jiangbyte.light.system.modular.shortcut.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.time.LocalDateTime;
import lombok.Data;

/** 快捷入口域契约。 */
public final class ShortcutDtos {

  private ShortcutDtos() {}

  /** 快捷入口创建入参。 */
  @Data
  public static class ShortcutCreateReq {
    @NotBlank(message = "resource_id 不能为空")
    private String resourceId;

    private String sort;
  }

  /** 快捷入口更新入参。 */
  @Data
  public static class ShortcutUpdateReq {
    @NotBlank(message = "id 不能为空")
    private String id;

    private String resourceId;
    private String sort;
  }

  /** 快捷入口行。 */
  @Data
  public static class ShortcutItem {
    private String id;
    private String resourceId;
    private String title;
    private String path;
    private String icon;
    private String sort;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
  }

  /** 快捷入口列表响应。 */
  @Data
  public static class ShortcutListResp {
    private List<ShortcutItem> items;
  }
}
