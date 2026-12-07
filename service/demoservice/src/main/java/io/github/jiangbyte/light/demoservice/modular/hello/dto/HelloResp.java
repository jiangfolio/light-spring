package io.github.jiangbyte.light.demoservice.modular.hello.dto;

import lombok.Data;

/** Hello 接口响应体。 */
@Data
public class HelloResp {

  /** 问候文案 */
  private String message;

  /** 请求携带的用户 ID（未传时为空字符串） */
  private String userId;
}
