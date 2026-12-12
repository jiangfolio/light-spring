package io.github.jiangbyte.light.system.api.session;

import io.github.jiangbyte.light.system.api.session.dto.SessionItem;
import io.github.jiangbyte.light.system.api.session.dto.SessionKickReq;
import io.github.jiangbyte.light.system.api.session.dto.SessionPageQuery;
import io.github.jiangbyte.light.system.api.session.dto.SessionStatsResp;
import io.github.jiangbyte.light.system.api.session.dto.SessionTokensQuery;
import io.github.jiangbyte.light.system.api.session.dto.SessionTokensResp;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 在线会话管理 HTTP 契约。
 */
public interface ISessionManageApi {

    /**
     * 会话-踢出会话（需二次确认）。
     */
    ApiResponse<Void> kick(SessionKickReq req);

    /**
     * 会话-分页列表（realm 缺省报业务错误）。
     */
    ApiResponse<PageResult<SessionItem>> page(SessionPageQuery query);

    /**
     * 会话-会话统计。
     */
    ApiResponse<SessionStatsResp> stats();

    /**
     * 会话-会话 Token 列表。
     */
    ApiResponse<SessionTokensResp> tokens(SessionTokensQuery query);
}
