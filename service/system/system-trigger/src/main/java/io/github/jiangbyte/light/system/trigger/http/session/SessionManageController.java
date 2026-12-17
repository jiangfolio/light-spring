package io.github.jiangbyte.light.system.trigger.http.session;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.api.session.ISessionManageApi;
import io.github.jiangbyte.light.system.api.session.result.SessionResult;
import io.github.jiangbyte.light.system.api.session.param.SessionKickParam;
import io.github.jiangbyte.light.system.api.session.param.SessionPageParam;
import io.github.jiangbyte.light.system.api.session.result.SessionStatsResult;
import io.github.jiangbyte.light.system.api.session.param.SessionTokensParam;
import io.github.jiangbyte.light.system.api.session.result.SessionTokensResult;
import io.github.jiangbyte.light.system.cases.session.service.ISessionManageCase;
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
public class SessionManageController implements ISessionManageApi {

    private final ISessionManageCase sessionManageCase;

    /**
     * 会话-踢出会话（需二次确认）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_SESSION_KICK, type = "system")
    @PostMapping("/kick")
    public ApiResponse<Void> kick(@RequestBody @Valid SessionKickParam req) {
        sessionManageCase.kick(req);
        return ApiResponse.ok();
    }

    /**
     * 会话-分页列表（realm 缺省报业务错误）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_SESSION_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<Page<SessionResult>> page(
            SessionPageParam query, Page<SessionResult> page) {
        return ApiResponse.ok(sessionManageCase.page(page, query));
    }

    /**
     * 会话-会话统计。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_SESSION_STATS, type = "system")
    @GetMapping("/stats")
    public ApiResponse<SessionStatsResult> stats() {
        return ApiResponse.ok(sessionManageCase.stats());
    }

    /**
     * 会话-会话 Token 列表。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_SESSION_TOKENS, type = "system")
    @GetMapping("/tokens")
    public ApiResponse<SessionTokensResult> tokens(SessionTokensParam query) {
        return ApiResponse.ok(sessionManageCase.tokens(query));
    }
}
