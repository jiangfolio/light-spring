package io.github.jiangbyte.light.demoservice.modular.hello.controller;

import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.demoservice.modular.hello.dto.HelloResp;
import io.github.jiangbyte.light.demoservice.modular.hello.service.HelloService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Hello 示例接口。 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class HelloController {

  private final HelloService helloService;

  /** GET /api/v1/hello：Hello 示例。 */
  @GetMapping("/hello")
  public ApiResponse<HelloResp> hello(
      @RequestParam(name = "user_id", required = false) String userId) {
    return ApiResponse.ok(helloService.hello(userId));
  }
}
