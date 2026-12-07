package io.github.jiangbyte.light.demoservice.modular.hello.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.demoservice.modular.hello.dto.HelloResp;
import org.springframework.stereotype.Service;

/** Hello 示例业务。 */
@Service
public class HelloService {

  /** 组装问候语。 */
  public HelloResp hello(String userId) {
    // 1. 判断是否携带 user_id，缺失时按匿名问候
    // 2. 组装响应体（Jackson 按 SNAKE_CASE 输出 user_id）
    HelloResp resp = new HelloResp();
    resp.setMessage(StrUtil.isBlank(userId) ? "Hello, world!" : "Hello, " + userId + "!");
    resp.setUserId(StrUtil.blankToDefault(userId, ""));
    return resp;
  }
}
