package io.github.jiangbyte.light.system.modular.session.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.session.result.SessionResult;
import io.github.jiangbyte.light.system.modular.session.param.SessionKickParam;
import io.github.jiangbyte.light.system.modular.session.param.SessionPageParam;
import io.github.jiangbyte.light.system.modular.session.result.SessionStatsResult;
import io.github.jiangbyte.light.system.modular.session.param.SessionTokensParam;
import io.github.jiangbyte.light.system.modular.session.result.SessionTokensResult;
import io.github.jiangbyte.light.system.modular.session.service.SessionManageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 在线会话管理接口。
 */
@RestController
@RequestMapping("/api/v1/session")
@RequiredArgsConstructor
public class SessionManageController {

    private final SessionManageService sessionManageService;

    /**
     * 会话-踢出会话（需二次确认）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_SESSION_KICK, type = "system")
    @PostMapping("/kick")
    public ApiResponse<Void> kick(@RequestBody @Valid SessionKickParam req) {
        sessionManageService.kick(req);
        return ApiResponse.ok();
    }

    /**
     * 会话-分页列表（realm 缺省报业务错误）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_SESSION_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<Page<SessionResult>> page(SessionPageParam query, Page<SessionResult> page) {
        return ApiResponse.ok(sessionManageService.page(page, query));
    }

    /**
     * 会话-会话统计。
     */
    @SaCheckPermission(value = Perm.SYSTEM_SESSION_STATS, type = "system")
    @GetMapping("/stats")
    public ApiResponse<SessionStatsResult> stats() {
        return ApiResponse.ok(sessionManageService.stats());
    }

    /**
     * 会话-会话 Token 列表。
     */
    @SaCheckPermission(value = Perm.SYSTEM_SESSION_TOKENS, type = "system")
    @GetMapping("/tokens")
    public ApiResponse<SessionTokensResult> tokens(SessionTokensParam query) {
        return ApiResponse.ok(sessionManageService.tokens(query));
    }
}
