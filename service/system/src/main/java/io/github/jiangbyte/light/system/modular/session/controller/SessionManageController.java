package io.github.jiangbyte.light.system.modular.session.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.session.dto.SessionDtos.SessionItem;
import io.github.jiangbyte.light.system.modular.session.dto.SessionDtos.SessionKickReq;
import io.github.jiangbyte.light.system.modular.session.dto.SessionDtos.SessionPageQuery;
import io.github.jiangbyte.light.system.modular.session.dto.SessionDtos.SessionStatsResp;
import io.github.jiangbyte.light.system.modular.session.dto.SessionDtos.SessionTokensQuery;
import io.github.jiangbyte.light.system.modular.session.dto.SessionDtos.SessionTokensResp;
import io.github.jiangbyte.light.system.modular.session.service.SessionManageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 在线会话管理接口。 */
@RestController
@RequestMapping("/api/v1/session")
@RequiredArgsConstructor
public class SessionManageController {

  private final SessionManageService sessionManageService;

  /** 会话-踢出会话（需二次确认）。 */
  @SaCheckPermission(Perm.SYSTEM_SESSION_KICK)
  @PostMapping("/kick")
  public ApiResponse<Void> kick(@RequestBody @Valid SessionKickReq req) {
    sessionManageService.kick(req);
    return ApiResponse.ok();
  }

  /** 会话-分页列表（realm 缺省报业务错误）。 */
  @SaCheckPermission(Perm.SYSTEM_SESSION_PAGE)
  @GetMapping("/page")
  public ApiResponse<PageResult<SessionItem>> page(SessionPageQuery query) {
    return ApiResponse.ok(sessionManageService.page(query));
  }

  /** 会话-会话统计。 */
  @SaCheckPermission(Perm.SYSTEM_SESSION_STATS)
  @GetMapping("/stats")
  public ApiResponse<SessionStatsResp> stats() {
    return ApiResponse.ok(sessionManageService.stats());
  }

  /** 会话-会话 Token 列表。 */
  @SaCheckPermission(Perm.SYSTEM_SESSION_TOKENS)
  @GetMapping("/tokens")
  public ApiResponse<SessionTokensResp> tokens(SessionTokensQuery query) {
    return ApiResponse.ok(sessionManageService.tokens(query));
  }
}
