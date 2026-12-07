package io.github.jiangbyte.light.system.modular.config.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.config.dto.ConfigDtos.ConfigItem;
import io.github.jiangbyte.light.system.modular.config.dto.ConfigDtos.ConfigUpdateReq;
import io.github.jiangbyte.light.system.modular.config.dto.ConfigDtos.SecurityConfigPageQuery;
import io.github.jiangbyte.light.system.modular.config.service.SecurityConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 网络安全策略配置接口。 */
@RestController
@RequestMapping("/api/v1/config/security")
@RequiredArgsConstructor
public class SecurityConfigController {

  private final SecurityConfigService securityConfigService;

  /** 配置-安全策略分页。 */
  @SaCheckPermission(Perm.SYSTEM_SECURITY_CONFIG_PAGE)
  @GetMapping("/page")
  public ApiResponse<PageResult<ConfigItem>> page(SecurityConfigPageQuery query) {
    return ApiResponse.ok(securityConfigService.page(query));
  }

  /** 配置-安全策略更新（需二次确认）。 */
  @SaCheckPermission(Perm.SYSTEM_SECURITY_CONFIG_UPDATE)
  @PostMapping("/update")
  public ApiResponse<Void> update(@RequestBody @Valid ConfigUpdateReq req) {
    securityConfigService.update(req);
    return ApiResponse.ok();
  }
}
