package io.github.jiangbyte.light.system.cases.session.service;

import io.github.jiangbyte.light.system.api.session.dto.SessionItem;
import io.github.jiangbyte.light.system.api.session.dto.SessionKickReq;
import io.github.jiangbyte.light.system.api.session.dto.SessionPageQuery;
import io.github.jiangbyte.light.system.api.session.dto.SessionStatsResp;
import io.github.jiangbyte.light.system.api.session.dto.SessionTokensQuery;
import io.github.jiangbyte.light.system.api.session.dto.SessionTokensResp;
import io.github.jiangbyte.light.types.page.PageResult;

/**
 * 在线会话管理用例契约。
 */
public interface ISessionManageCase {

    /**
     * 在线用户聚合分页（realm 必填；username 模糊；admin 非全局受数据范围约束）。
     */
    PageResult<SessionItem> page(SessionPageQuery query);

    /**
     * 会话统计：两端在线/签发计数与占比。
     */
    SessionStatsResp stats();

    /**
     * 某用户在线 Token 列表（句柄为 SHA-256，不回传明文）。
     */
    SessionTokensResp tokens(SessionTokensQuery query);

    /**
     * 踢出会话：需二次确认；admin 端同时注销 Sa-Token。
     */
    void kick(SessionKickReq req);
}
