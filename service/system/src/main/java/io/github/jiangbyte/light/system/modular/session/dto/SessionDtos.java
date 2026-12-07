package io.github.jiangbyte.light.system.modular.session.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.time.LocalDateTime;
import lombok.Data;

/** 在线会话域契约。 */
public final class SessionDtos {

  private SessionDtos() {}

  /** 踢出会话入参。 */
  @Data
  public static class SessionKickReq {
    /** admin | biz */
    @NotBlank(message = "realm 仅支持 admin 或 biz")
    private String realm;

    @NotBlank(message = "user_id 不能为空")
    private String userId;

    /** 空则踢该用户全部 */
    private String tokenId;
  }

  /** 会话分页查询（realm 缺省报业务错误）。 */
  @Data
  public static class SessionPageQuery {
    private String page;
    private String page_size;
    private String realm;
    private String username;
  }

  /** 会话 Token 查询。 */
  @Data
  public static class SessionTokensQuery {
    private String realm;
    private String user_id;
  }

  /** 在线用户聚合行。 */
  @Data
  public static class SessionItem {
    private String userId;
    private String username;
    private String nickname;
    private String ip;
    private String location;
    private LocalDateTime loginAt;
    private String tokenCount;
    private String realm;
  }

  /** 会话统计响应。 */
  @Data
  public static class SessionStatsResp {
    private String onlineTotal;
    private String issuedTotal;
    private String issued1h;
    private String adminOnline;
    private String bizOnline;
    private String adminRatioPct;
    private String bizRatioPct;
  }

  /** 会话 Token 行。 */
  @Data
  public static class SessionTokenItem {
    /** SHA-256 句柄，用于踢单条 */
    private String id;

    private String masked;
    private String ip;
    private String userAgent;
    private LocalDateTime loginAt;
  }

  /** 会话 Token 列表响应。 */
  @Data
  public static class SessionTokensResp {
    private List<SessionTokenItem> items;
  }
}
