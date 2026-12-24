package io.github.jiangbyte.light.system.cases.session.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.shared.core.SaTokenKits;
import io.github.jiangbyte.light.system.domain.session.adapter.repository.ISessionRepository;
import io.github.jiangbyte.light.system.domain.session.model.entity.SessionUserEntity;
import io.github.jiangbyte.light.system.domain.session.service.ISessionService;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.shared.core.exception.BizException;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAdminSessionMetaStorePort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IDataScopePort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IReauthPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ISessionRegistryPort;
import io.github.jiangbyte.light.system.api.session.result.SessionResult;
import io.github.jiangbyte.light.system.api.session.param.SessionKickParam;
import io.github.jiangbyte.light.system.api.session.param.SessionPageParam;
import io.github.jiangbyte.light.system.api.session.result.SessionStatsResult;
import io.github.jiangbyte.light.system.api.session.result.SessionTokenResult;
import io.github.jiangbyte.light.system.api.session.param.SessionTokensParam;
import io.github.jiangbyte.light.system.api.session.result.SessionTokensResult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import io.github.jiangbyte.light.system.domain.session.enums.SessionRealm;

/**
 * 在线会话管理：基于登记簿分页/统计/令牌/强退。 admin 端强退同时注销 Sa-Token；portal 端登记簿由 portal 服务维护（本服务踢出仅摘登记）。
 */
@Service
@RequiredArgsConstructor
public class SessionManageCase implements ISessionManageCase {

    private final ISessionRegistryPort registry;
    private final IReauthPort reauthSupport;
    private final IDataScopePort dataScopeSupport;
    private final IAdminSessionMetaStorePort sessionMetaStore;
    private final ISessionRepository sessionRepository;
    private final ISessionService sessionService;
    private final ICurrentUserPort currentUser;

    /**
     * 在线用户聚合分页（realm 必填；username 模糊；admin 非全局受数据范围约束）。
     */
    @Override
    public Page<SessionResult> page(Page<?> page, SessionPageParam query) {
        // 1. realm 校验：缺省或非法直接业务错误；portal 端额外要求门户用户分页权限
        String realm = sessionService.requireRealm(query.getRealm());
        if (sessionService.requiresPortalPermission(realm)
                && !SaTokenKits.SYSTEM.hasPermission("biz:user:page")) {
            throw BizException.forbidden("无门户会话管理权限");
        }
        long offset = (page.getCurrent() - 1) * page.getSize();
        String kw = StrUtil.trimToEmpty(query.getUsername());
        // 2. 判定是否需先按数据范围过滤：仅 admin 非全局需要（portal/全局走 Redis ZSET 分页）
        boolean zsetPage = !sessionService.isAdminRealm(realm);
        IDataScopePort.DataScopeResult scope = null;
        if (!zsetPage) {
            scope = dataScopeSupport.resolve(currentUser.userId());
            if (scope instanceof IDataScopePort.DataScopeResult.All) {
                zsetPage = true;
            }
        }
        if (zsetPage) {
            // 3a. ZSET 分页（无关键字走 ZREVRANGE，有关键字先过滤再切页）
            ISessionRegistryPort.OnlinePage res =
                    registry.pageOnlineUsers(realm, offset, page.getSize(), kw);
            List<SessionResult> items = res.items().stream().map(a -> toSessionItem(a, realm)).toList();
            Page<SessionResult> result =
                    new Page<>(page.getCurrent(), page.getSize(), res.total());
            result.setRecords(items);
            return result;
        }
        // 3b. admin 非全局：全量聚合 → 关键字 + 数据范围过滤 → 排序 → 切页
        List<ISessionRegistryPort.OnlineAgg> all = registry.aggregateOnlineUsers(realm);
        List<ISessionRegistryPort.OnlineAgg> visible = filterByScope(all, scope, kw);
        visible.sort(Comparator.comparingLong(ISessionRegistryPort.OnlineAgg::loginAt).reversed());
        long total = visible.size();
        int from = (int) Math.min(offset, total);
        int to = (int) Math.min(from + page.getSize(), total);
        List<SessionResult> items =
                visible.subList(from, to).stream().map(a -> toSessionItem(a, realm)).toList();
        Page<SessionResult> result = new Page<>(page.getCurrent(), page.getSize(), total);
        result.setRecords(items);
        return result;
    }

    /**
     * 按关键字 + 操作者数据范围过滤在线用户（Self 仅本人；组织集合看 org_id）。
     */
    private List<ISessionRegistryPort.OnlineAgg> filterByScope(
            List<ISessionRegistryPort.OnlineAgg> users,
            IDataScopePort.DataScopeResult scope,
            String keyword) {
        long opId = currentUser.userId();
        Map<Long, Long> orgByUid =
                sessionRepository.findOrgIdsByIds(
                        users.stream().map(ISessionRegistryPort.OnlineAgg::userId).toList());
        List<ISessionRegistryPort.OnlineAgg> filtered = new ArrayList<>();
        for (ISessionRegistryPort.OnlineAgg agg : users) {
            // 关键字过滤：用户名/昵称模糊匹配
            if (!keyword.isEmpty()
                    && !agg.username().contains(keyword)
                    && !agg.nickname().contains(keyword)) {
                continue;
            }
            long orgId = orgByUid.getOrDefault(agg.userId(), 0L);
            try {
                dataScopeSupport.assertAllowUser(scope, opId, agg.userId(), orgId);
                filtered.add(agg);
            } catch (BizException ignored) {
                // 不在范围内，跳过
            }
        }
        return filtered;
    }

    /**
     * 会话统计：两端在线/签发计数与占比。
     */
    @Override
    public SessionStatsResult stats() {
        // 1. 分别统计两端在线与签发
        long adminOnline = registry.countOnline(SessionRealm.ADMIN.code());
        long portalOnline = registry.countOnline(SessionRealm.PORTAL.code());
        long onlineTotal = adminOnline + portalOnline;
        long issuedTotal =
                registry.issuedTotal(SessionRealm.ADMIN.code())
                        + registry.issuedTotal(SessionRealm.PORTAL.code());
        long issued1h =
                registry.issuedSince(SessionRealm.ADMIN.code(), now() - 3600)
                        + registry.issuedSince(SessionRealm.PORTAL.code(), now() - 3600);
        // 2. 占比（按在线 token）
        long adminPct = onlineTotal > 0 ? adminOnline * 100 / onlineTotal : 0;
        // 3. 组装响应
        SessionStatsResult resp = new SessionStatsResult();
        resp.setOnlineTotal(String.valueOf(onlineTotal));
        resp.setIssuedTotal(String.valueOf(issuedTotal));
        resp.setIssued1h(String.valueOf(issued1h));
        resp.setAdminOnline(String.valueOf(adminOnline));
        resp.setPortalOnline(String.valueOf(portalOnline));
        resp.setAdminRatioPct(String.valueOf(adminPct));
        resp.setPortalRatioPct(String.valueOf(onlineTotal > 0 ? 100 - adminPct : 0));
        return resp;
    }

    /**
     * 某用户在线 Token 列表（句柄为 SHA-256，不回传明文）。
     */
    @Override
    public SessionTokensResult tokens(SessionTokensParam query) {
        // 1. 校验 realm 与目标用户；portal 须门户用户分页权限，admin 目标须在数据范围内
        String realm = sessionService.requireRealm(query.getRealm());
        if (query.getUserId() == null) {
            throw BizException.badRequest("用户 ID 不能为空");
        }
        long userId = query.getUserId();
        assertSessionTargetAccess(realm, userId);
        // 2. 过滤该用户条目并脱敏展示
        List<SessionTokenResult> items = new ArrayList<>();
        for (ISessionRegistryPort.TokenEntry entry : registry.listOnline(realm)) {
            if (entry.userId() != userId) {
                continue;
            }
            SessionTokenResult item = new SessionTokenResult();
            item.setId(entry.handle());
            item.setMasked(registry.maskToken(entry.token()));
            item.setIp(entry.ip());
            item.setUserAgent(entry.userAgent());
            item.setLoginAt(registry.formatLoginAt(entry.loginAt()));
            items.add(item);
        }
        SessionTokensResult resp = new SessionTokensResult();
        resp.setItems(items);
        return resp;
    }

    /**
     * 踢出会话：需二次确认；admin 端同时注销 Sa-Token。
     */
    @Override
    public void kick(SessionKickParam req) {
        // 1. 二次确认票据（一次性）
        long operator = currentUser.userId();
        reauthSupport.require(operator);
        String realm = sessionService.requireRealm(req.getRealm());
        long userId = req.getUserId();
        // 2. 保护：内置账号与本人不可踢
        sessionService.assertKickable(operator, userId);
        // 2.5 会话目标访问校验：portal 须门户用户分页权限；admin 目标须在数据范围内
        assertSessionTargetAccess(realm, userId);
        // 3. 指定 token：按句柄注销；否则清空该用户全部
        if (StrUtil.isNotBlank(req.getTokenId())) {
            ISessionRegistryPort.TokenEntry removed = registry.removeByHandle(realm, req.getTokenId().trim());
            if (removed != null && sessionService.isAdminRealm(realm)) {
                sessionMetaStore.delete(removed.token());
                SaTokenKits.SYSTEM.logoutByTokenValue(removed.token());
            }
            return;
        }
        List<ISessionRegistryPort.TokenEntry> removed = registry.clearUser(realm, userId);
        if (sessionService.isAdminRealm(realm)) {
            for (ISessionRegistryPort.TokenEntry entry : removed) {
                sessionMetaStore.delete(entry.token());
                SaTokenKits.SYSTEM.logoutByTokenValue(entry.token());
            }
        }
    }

    /**
     * 会话目标访问校验：portal 须门户用户分页权限；admin 目标用户须在操作者数据范围内。
     */
    private void assertSessionTargetAccess(String realm, long targetUserId) {
        if (sessionService.requiresPortalPermission(realm)) {
            if (!SaTokenKits.SYSTEM.hasPermission("biz:user:page")) {
                throw BizException.forbidden("无门户会话管理权限");
            }
            return;
        }
        // admin：目标用户须在操作者数据范围内
        long operator = currentUser.userId();
        SessionUserEntity target = sessionService.requireTargetUser(targetUserId);
        dataScopeSupport.assertAllowUser(
                dataScopeSupport.resolve(operator),
                operator,
                targetUserId,
                target.getOrgId() == null ? 0 : target.getOrgId());
    }

    private long now() {
        return System.currentTimeMillis() / 1000;
    }

    private SessionResult toSessionItem(ISessionRegistryPort.OnlineAgg agg, String realm) {
        SessionResult item = new SessionResult();
        item.setUserId(agg.userId());
        item.setUsername(agg.username());
        item.setNickname(agg.nickname());
        item.setIp(agg.ip());
        item.setLocation("-");
        item.setLoginAt(registry.formatLoginAt(agg.loginAt()));
        item.setTokenCount(String.valueOf(agg.tokenCount()));
        item.setRealm(realm);
        return item;
    }
}
