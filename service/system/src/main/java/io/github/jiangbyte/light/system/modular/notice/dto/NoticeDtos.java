package io.github.jiangbyte.light.system.modular.notice.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import lombok.Data;

/** 通知公告域契约。 */
public final class NoticeDtos {

  private NoticeDtos() {}

  /** 公告创建入参。 */
  @Data
  public static class NoticeCreateReq {
    @NotBlank(message = "标题不能为空")
    private String title;

    @NotBlank(message = "正文不能为空")
    private String content;

    /** 1通知 2公告 */
    @NotBlank(message = "类型不能为空")
    private String type;

    /** admin|portal */
    @NotBlank(message = "端侧不能为空")
    private String side;

    private String sort;
    private String remark;
  }

  /** 公告更新入参（仅更新传入字段）。 */
  @Data
  public static class NoticeUpdateReq {
    @NotBlank(message = "id 不能为空")
    private String id;

    private String title;
    private String content;
    private String type;

    /** 0草稿 1已发布；发布时记录发布时间 */
    private String status;

    private String side;
    private String sort;
    private String remark;
  }

  /** 公告详情查询。 */
  @Data
  public static class NoticeDetailQuery {
    private String id;
  }

  /** 公告分页查询。 */
  @Data
  public static class NoticePageQuery {
    private String page;
    private String page_size;
    private String side;
    private String title;
    private String type;
    private String status;
  }

  /** 已发布公告分页查询（固定 status=1）。 */
  @Data
  public static class NoticePublishedPageQuery {
    private String page;
    private String page_size;
    private String side;
    private String title;
    private String type;
  }

  /** 公告行。 */
  @Data
  public static class NoticeInfo {
    private String id;
    private String title;
    private String content;
    private String type;
    private String status;
    private String side;
    private String sort;
    private LocalDateTime publishAt;
    private String remark;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
  }
}
