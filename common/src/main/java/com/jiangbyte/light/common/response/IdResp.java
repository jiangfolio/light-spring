package com.jiangbyte.light.common.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 通用 ID 响应（数字字符串，与契约一致）。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IdResp {

  private String id;

  public static IdResp of(long id) {
    return new IdResp(String.valueOf(id));
  }
}
