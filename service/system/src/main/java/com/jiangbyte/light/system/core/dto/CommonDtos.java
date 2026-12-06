package com.jiangbyte.light.system.core.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Data;

/** 跨模块共享契约：ID 返回与批量 ID 入参。 */
public final class CommonDtos {

  private CommonDtos() {}

  /** 创建类接口返回：{id}。 */
  @Data
  public static class IdResp {
    private String id;
  }

  /** 批量删除入参：{ids}。 */
  @Data
  public static class IdsReq {
    @NotEmpty(message = "缺少 ids")
    private List<String> ids;
  }
}
