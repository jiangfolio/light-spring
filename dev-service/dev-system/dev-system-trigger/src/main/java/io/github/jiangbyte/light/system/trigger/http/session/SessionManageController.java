package io.github.jiangbyte.light.system.trigger.http.session;

import io.github.jiangbyte.light.shared.core.LoginTypes;
import io.github.jiangbyte.light.shared.core.audit.AuditLog;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;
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
import io.github.jiangbyte.light.shared.core.norepeat.NoRepeat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 在线会话管理接口。
 */
@Tag(name = "在线会话管理接口")
@RestController
@RequestMapping("/api/v1/session")
@RequiredArgsConstructor
@AuditLog(module = "会话")
public class SessionManageController implements ISessionManageApi {

    private final ISessionManageCase sessionManageCase;

    /**
     * 会话-踢出会话（需二次确认）。
     */
    @Override
    @SaCheckPermission(value = "system:session:kick", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "会话",
            name = "kick",
            query = false,
            category = AuditLog.Category.OPERATION,
            summary = "会话：kick",
            failSummary = "会话：kick失败：#{#safeError}")
    @Operation(summary = "会话-踢出会话（需二次确认）")
    @NoRepeat
    @PostMapping("/kick")
    public Result<Void> kick(@RequestBody @Valid SessionKickParam req) {
        sessionManageCase.kick(req);
        return Result.success();
    }

    /**
     * 会话-分页列表（realm 缺省报业务错误）。
     */
    @Override
    @SaCheckPermission(value = "system:session:page", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "会话",
            name = "分页查询",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "会话：分页查询，本页 #{#result?.data?.records?.size() ?: 0} 条，合计 #{#result?.data?.total ?: 0} 条",
            failSummary = "会话：分页查询失败：#{#safeError}")
    @Operation(summary = "会话-分页列表（realm 缺省报业务错误）")
    @GetMapping("/page")
    public Result<Page<SessionResult>> page(
            SessionPageParam query, Page<SessionResult> page) {
        return Result.success(sessionManageCase.page(page, query));
    }

    /**
     * 会话-会话统计。
     */
    @Override
    @SaCheckPermission(value = "system:session:stats", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "会话",
            name = "stats",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "会话：stats",
            failSummary = "会话：stats失败：#{#safeError}")
    @Operation(summary = "会话-会话统计")
    @GetMapping("/stats")
    public Result<SessionStatsResult> stats() {
        return Result.success(sessionManageCase.stats());
    }

    /**
     * 会话-会话 Token 列表。
     */
    @Override
    @SaCheckPermission(value = "system:session:tokens", type = LoginTypes.SYSTEM)
    @AuditLog(
            module = "会话",
            name = "tokens",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "会话：tokens",
            failSummary = "会话：tokens失败：#{#safeError}")
    @Operation(summary = "会话-会话 Token 列表")
    @GetMapping("/tokens")
    public Result<SessionTokensResult> tokens(SessionTokensParam query) {
        return Result.success(sessionManageCase.tokens(query));
    }
}
