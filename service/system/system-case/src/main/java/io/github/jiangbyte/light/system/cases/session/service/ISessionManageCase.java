package io.github.jiangbyte.light.system.cases.session.service;

import io.github.jiangbyte.light.system.api.session.result.SessionResult;
import io.github.jiangbyte.light.system.api.session.param.SessionKickParam;
import io.github.jiangbyte.light.system.api.session.param.SessionPageParam;
import io.github.jiangbyte.light.system.api.session.result.SessionStatsResult;
import io.github.jiangbyte.light.system.api.session.param.SessionTokensParam;
import io.github.jiangbyte.light.system.api.session.result.SessionTokensResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 在线会话管理用例契约。
 */
public interface ISessionManageCase {

    /**
     * 在线用户聚合分页（realm 必填；username 模糊；admin 非全局受数据范围约束）。
     */
    Page<SessionResult> page(Page<?> page, SessionPageParam query);

    /**
     * 会话统计：两端在线/签发计数与占比。
     */
    SessionStatsResult stats();

    /**
     * 某用户在线 Token 列表（句柄为 SHA-256，不回传明文）。
     */
    SessionTokensResult tokens(SessionTokensParam query);

    /**
     * 踢出会话：需二次确认；admin 端同时注销 Sa-Token。
     */
    void kick(SessionKickParam req);
}
