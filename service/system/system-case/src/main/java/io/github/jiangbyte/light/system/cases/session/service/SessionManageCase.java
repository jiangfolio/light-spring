package io.github.jiangbyte.light.system.cases.session.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.infrastructure.auth.SaTokenKits;
import io.github.jiangbyte.light.system.domain.session.adapter.repository.ISessionRepository;
import io.github.jiangbyte.light.system.domain.session.model.entity.SessionUserEntity;
import io.github.jiangbyte.light.system.domain.session.service.ISessionService;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.types.page.PageQuery;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.util.IdUtil;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAdminSessionMetaStorePort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IDataScopePort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IReauthPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ISessionRegistryPort;
import io.github.jiangbyte.light.system.api.session.dto.SessionItem;
import io.github.jiangbyte.light.system.api.session.dto.SessionKickReq;
import io.github.jiangbyte.light.system.api.session.dto.SessionPageQuery;
import io.github.jiangbyte.light.system.api.session.dto.SessionStatsResp;
import io.github.jiangbyte.light.system.api.session.dto.SessionTokenItem;
import io.github.jiangbyte.light.system.api.session.dto.SessionTokensQuery;
import io.github.jiangbyte.light.system.api.session.dto.SessionTokensResp;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 在线会话管理：基于登记簿分页/统计/令牌/强退。 admin 端强退同时注销 Sa-Token；biz 端登记簿由 portal 服务维护（本服务踢出仅摘登记）。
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
    public PageResult<SessionItem> page(SessionPageQuery query) {
        // 1. realm 校验：缺省或非法直接业务错误；biz 端额外要求门户用户分页权限（对齐 gozero）
        String realm = sessionService.requireRealm(query.getRealm());
        if (sessionService.requiresPortalPermission(realm)
                && !SaTokenKits.SYSTEM.hasPermission(Perm.BIZ_USER_PAGE)) {
            throw BizException.forbidden("无门户会话管理权限");
        }
        var page = PageQuery.of(query.getPage(), query.getPage_size());
        long offset = (page.page() - 1) * page.pageSize();
        String kw = StrUtil.trimToEmpty(query.getUsername());
        // 2. 判定是否需先按数据范围过滤：仅 admin 非全局需要（biz/全局走 Redis ZSET 分页）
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
            ISessionRegistryPort.OnlinePage res = registry.pageOnlineUsers(realm, offset, page.pageSize(), kw);
            List<SessionItem> items = res.items().stream().map(a -> toSessionItem(a, realm)).toList();
            return PageResult.of(items, page.page(), page.pageSize(), res.total());
        }
        // 3b. admin 非全局：全量聚合 → 关键字 + 数据范围过滤 → 排序 → 切页
        List<ISessionRegistryPort.OnlineAgg> all = registry.aggregateOnlineUsers(realm);
        List<ISessionRegistryPort.OnlineAgg> visible = filterByScope(all, scope, kw);
        visible.sort(Comparator.comparingLong(ISessionRegistryPort.OnlineAgg::loginAt).reversed());
        long total = visible.size();
        int from = (int) Math.min(offset, total);
        int to = (int) Math.min(from + page.pageSize(), total);
        List<SessionItem> items =
                visible.subList(from, to).stream().map(a -> toSessionItem(a, realm)).toList();
        return PageResult.of(items, page.page(), page.pageSize(), total);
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
    public SessionStatsResp stats() {
        // 1. 分别统计两端在线与签发
        long adminOnline = registry.countOnline(ISessionRegistryPort.REALM_ADMIN);
        long bizOnline = registry.countOnline(ISessionRegistryPort.REALM_BIZ);
        long onlineTotal = adminOnline + bizOnline;
        long issuedTotal =
                registry.issuedTotal(ISessionRegistryPort.REALM_ADMIN)
                        + registry.issuedTotal(ISessionRegistryPort.REALM_BIZ);
        long issued1h =
                registry.issuedSince(ISessionRegistryPort.REALM_ADMIN, now() - 3600)
                        + registry.issuedSince(ISessionRegistryPort.REALM_BIZ, now() - 3600);
        // 2. 占比（按在线 token）
        long adminPct = onlineTotal > 0 ? adminOnline * 100 / onlineTotal : 0;
        // 3. 组装响应
        SessionStatsResp resp = new SessionStatsResp();
        resp.setOnlineTotal(String.valueOf(onlineTotal));
        resp.setIssuedTotal(String.valueOf(issuedTotal));
        resp.setIssued1h(String.valueOf(issued1h));
        resp.setAdminOnline(String.valueOf(adminOnline));
        resp.setBizOnline(String.valueOf(bizOnline));
        resp.setAdminRatioPct(String.valueOf(adminPct));
        resp.setBizRatioPct(String.valueOf(onlineTotal > 0 ? 100 - adminPct : 0));
        return resp;
    }

    /**
     * 某用户在线 Token 列表（句柄为 SHA-256，不回传明文）。
     */
    @Override
    public SessionTokensResp tokens(SessionTokensQuery query) {
        // 1. 校验 realm 与目标用户；biz 须门户用户分页权限，admin 目标须在数据范围内
        String realm = sessionService.requireRealm(query.getRealm());
        long userId = IdUtil.requireLong(query.getUser_id(), "user_id");
        assertSessionTargetAccess(realm, userId);
        // 2. 过滤该用户条目并脱敏展示
        List<SessionTokenItem> items = new ArrayList<>();
        for (ISessionRegistryPort.TokenEntry entry : registry.listOnline(realm)) {
            if (entry.userId() != userId) {
                continue;
            }
            SessionTokenItem item = new SessionTokenItem();
            item.setId(entry.handle());
            item.setMasked(registry.maskToken(entry.token()));
            item.setIp(entry.ip());
            item.setUserAgent(entry.userAgent());
            item.setLoginAt(registry.formatLoginAt(entry.loginAt()));
            items.add(item);
        }
        SessionTokensResp resp = new SessionTokensResp();
        resp.setItems(items);
        return resp;
    }

    /**
     * 踢出会话：需二次确认；admin 端同时注销 Sa-Token。
     */
    @Override
    public void kick(SessionKickReq req) {
        // 1. 二次确认票据（一次性）
        long operator = currentUser.userId();
        reauthSupport.require(operator);
        String realm = sessionService.requireRealm(req.getRealm());
        long userId = IdUtil.requireLong(req.getUserId(), "user_id");
        // 2. 保护：内置账号与本人不可踢
        sessionService.assertKickable(operator, userId);
        // 2.5 会话目标访问校验：biz 须门户用户分页权限；admin 目标须在数据范围内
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
     * 会话目标访问校验：biz 须门户用户分页权限；admin 目标用户须在操作者数据范围内（对齐 gozero assertSessionTargetAccess）。
     */
    private void assertSessionTargetAccess(String realm, long targetUserId) {
        if (sessionService.requiresPortalPermission(realm)) {
            if (!SaTokenKits.SYSTEM.hasPermission(Perm.BIZ_USER_PAGE)) {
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

    private SessionItem toSessionItem(ISessionRegistryPort.OnlineAgg agg, String realm) {
        SessionItem item = new SessionItem();
        item.setUserId(String.valueOf(agg.userId()));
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
