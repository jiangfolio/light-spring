package io.github.jiangbyte.light.system.api.session;

import io.github.jiangbyte.light.system.api.session.result.SessionResult;
import io.github.jiangbyte.light.system.api.session.param.SessionKickParam;
import io.github.jiangbyte.light.system.api.session.param.SessionPageParam;
import io.github.jiangbyte.light.system.api.session.result.SessionStatsResult;
import io.github.jiangbyte.light.system.api.session.param.SessionTokensParam;
import io.github.jiangbyte.light.system.api.session.result.SessionTokensResult;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 在线会话管理 HTTP 契约。
 */
public interface ISessionManageApi {

    /**
     * 会话-踢出会话（需二次确认）。
     */
    ApiResponse<Void> kick(SessionKickParam req);

    /**
     * 会话-分页列表（realm 缺省报业务错误）。
     */
    ApiResponse<PageResult<SessionResult>> page(SessionPageParam query);

    /**
     * 会话-会话统计。
     */
    ApiResponse<SessionStatsResult> stats();

    /**
     * 会话-会话 Token 列表。
     */
    ApiResponse<SessionTokensResult> tokens(SessionTokensParam query);
}
