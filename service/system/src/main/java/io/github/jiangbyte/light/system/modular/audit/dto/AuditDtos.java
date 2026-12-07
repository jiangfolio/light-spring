package io.github.jiangbyte.light.system.modular.audit.dto;

import java.time.LocalDateTime;
import lombok.Data;

/** 审计域契约：登录/操作日志分页与导出、完整性巡检。 */
public final class AuditDtos {

  private AuditDtos() {}

  /** 登录日志分页查询。 */
  @Data
  public static class AuditLoginPageQuery {
    private String page;
    private String page_size;
    private String username;
    private String result;
  }

  /** 我的登录日志分页查询（用户名取登录态）。 */
  @Data
  public static class AuditLoginMyPageQuery {
    private String page;
    private String page_size;
    private String result;
  }

  /** 操作日志分页查询。 */
  @Data
  public static class AuditOperPageQuery {
    private String page;
    private String page_size;
    private String username;
    private String module;
    private String result;
  }

  /** 我的操作日志分页查询（用户取登录态）。 */
  @Data
  public static class AuditOperMyPageQuery {
    private String page;
    private String page_size;
    private String module;
    private String result;
  }

  /** 登录日志导出查询（时间半开区间 [from, to)）。 */
  @Data
  public static class AuditLoginExportQuery {
    private String username;
    private String result;
    private String created_from;
    private String created_to;
  }

  /** 操作日志导出查询。 */
  @Data
  public static class AuditOperExportQuery {
    private String username;
    private String module;
    private String result;
    private String created_from;
    private String created_to;
  }

  /** 完整性巡检查询。 */
  @Data
  public static class AuditIntegrityCheckQuery {
    private String limit;
  }

  /** 完整性巡检响应。 */
  @Data
  public static class AuditIntegrityCheckResp {
    /** 1 通过，0 异常 */
    private String loginOk;

    private String operOk;
    private String loginChecked;
    private String operChecked;
    private String message;
  }

  /** 登录日志行。 */
  @Data
  public static class AuditLoginItem {
    private String id;
    private String userId;
    private String username;
    private String ip;
    private String userAgent;
    private String result;
    private String resultName;
    private String message;
    private LocalDateTime createdAt;
  }

  /** 操作日志行。 */
  @Data
  public static class AuditOperItem {
    private String id;
    private String userId;
    private String username;
    private String module;
    private String action;
    private String method;
    private String path;
    private String reqBody;
    private String ip;
    private String latencyMs;
    private String result;
    private String resultName;
    private String message;
    private LocalDateTime createdAt;
  }
}
