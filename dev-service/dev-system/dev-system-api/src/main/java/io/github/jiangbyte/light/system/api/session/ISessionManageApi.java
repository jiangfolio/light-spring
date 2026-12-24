package io.github.jiangbyte.light.system.api.session;

import io.github.jiangbyte.light.system.api.session.result.SessionResult;
import io.github.jiangbyte.light.system.api.session.param.SessionKickParam;
import io.github.jiangbyte.light.system.api.session.param.SessionPageParam;
import io.github.jiangbyte.light.system.api.session.result.SessionStatsResult;
import io.github.jiangbyte.light.system.api.session.param.SessionTokensParam;
import io.github.jiangbyte.light.system.api.session.result.SessionTokensResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;

/**
 * 在线会话管理 HTTP 契约。
 */
public interface ISessionManageApi {

    /**
     * 会话-踢出会话（需二次确认）。
     */
    Result<Void> kick(SessionKickParam req);

    /**
     * 会话-分页列表（realm 缺省报业务错误）。
     */
    Result<Page<SessionResult>> page(SessionPageParam query, Page<SessionResult> page);

    /**
     * 会话-会话统计。
     */
    Result<SessionStatsResult> stats();

    /**
     * 会话-会话 Token 列表。
     */
    Result<SessionTokensResult> tokens(SessionTokensParam query);
}
