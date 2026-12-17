package io.github.jiangbyte.light.system.modular.session.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.auth.SaTokenKits;
import io.github.jiangbyte.light.common.exception.BizException;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.core.support.AdminSessionMetaStore;
import io.github.jiangbyte.light.system.core.support.DataScopeSupport;
import io.github.jiangbyte.light.system.core.support.ReauthSupport;
import io.github.jiangbyte.light.system.core.support.SessionRegistry;
import io.github.jiangbyte.light.system.modular.session.result.SessionResult;
import io.github.jiangbyte.light.system.modular.session.param.SessionKickParam;
import io.github.jiangbyte.light.system.modular.session.param.SessionPageParam;
import io.github.jiangbyte.light.system.modular.session.result.SessionStatsResult;
import io.github.jiangbyte.light.system.modular.session.result.SessionTokenResult;
import io.github.jiangbyte.light.system.modular.session.param.SessionTokensParam;
import io.github.jiangbyte.light.system.modular.session.result.SessionTokensResult;
import io.github.jiangbyte.light.system.modular.user.entity.SysUser;
import io.github.jiangbyte.light.system.modular.user.mapper.SysUserMapper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 在线会话管理：基于登记簿分页/统计/令牌/强退。 admin 端强退同时注销 Sa-Token；biz 端登记簿由 portal 服务维护（本服务踢出仅摘登记）。
 */
@Service
@RequiredArgsConstructor
public class SessionManageService {

    private final SessionRegistry registry;
    private final ReauthSupport reauthSupport;
    private final DataScopeSupport dataScopeSupport;
    private final SysUserMapper userMapper;
    private final AdminSessionMetaStore sessionMetaStore;

    /**
     * 在线用户聚合分页（realm 必填；username 模糊；admin 非全局受数据范围约束）。
     */
    public Page<SessionResult> page(Page<?> page, SessionPageParam query) {
        // 1. realm 校验：缺省或非法直接业务错误；biz 端额外要求门户用户分页权限（对齐 gozero）
        String realm = requireRealm(query.getRealm());
        if (SessionRegistry.REALM_BIZ.equals(realm)
                && !SaTokenKits.SYSTEM.hasPermission(Perm.BIZ_USER_PAGE)) {
            throw BizException.forbidden("无门户会话管理权限");
        }
        long offset = (page.getCurrent() - 1) * page.getSize();
        String kw = StrUtil.trimToEmpty(query.getUsername());
        // 2. 判定是否需先按数据范围过滤：仅 admin 非全局需要（biz/全局走 Redis ZSET 分页）
        boolean zsetPage = !SessionRegistry.REALM_ADMIN.equals(realm);
        DataScopeSupport.DataScopeResult scope = null;
        if (!zsetPage) {
            scope = dataScopeSupport.resolve(CurrentUser.userId());
            if (scope instanceof DataScopeSupport.DataScopeResult.All) {
                zsetPage = true;
            }
        }
        if (zsetPage) {
            // 3a. ZSET 分页（无关键字走 ZREVRANGE，有关键字先过滤再切页）
            SessionRegistry.OnlinePage res = registry.pageOnlineUsers(realm, offset, page.getSize(), kw);
            List<SessionResult> items = res.items().stream().map(a -> toSessionItem(a, realm)).toList();
            Page<SessionResult> result =
                    new Page<>(page.getCurrent(), page.getSize(), res.total());
            result.setRecords(items);
            return result;
        }
        // 3b. admin 非全局：全量聚合 → 关键字 + 数据范围过滤 → 排序 → 切页
        List<SessionRegistry.OnlineAgg> all = registry.aggregateOnlineUsers(realm);
        List<SessionRegistry.OnlineAgg> visible = filterByScope(all, scope, kw);
        visible.sort(Comparator.comparingLong(SessionRegistry.OnlineAgg::loginAt).reversed());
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
    private List<SessionRegistry.OnlineAgg> filterByScope(
            List<SessionRegistry.OnlineAgg> users,
            DataScopeSupport.DataScopeResult scope,
            String keyword) {
        long opId = CurrentUser.userId();
        Map<Long, Long> orgByUid =
                loadOrgIds(users.stream().map(SessionRegistry.OnlineAgg::userId).toList());
        List<SessionRegistry.OnlineAgg> filtered = new ArrayList<>();
        for (SessionRegistry.OnlineAgg agg : users) {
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

    private Map<Long, Long> loadOrgIds(List<Long> userIds) {
        Map<Long, Long> result = new HashMap<>();
        if (userIds == null || userIds.isEmpty()) {
            return result;
        }
        List<Long> distinct = new ArrayList<>(new HashSet<>(userIds));
        for (int i = 0; i < distinct.size(); i += 500) {
            userMapper
                    .selectList(
                            new LambdaQueryWrapper<SysUser>()
                                    .select(SysUser::getId, SysUser::getOrgId)
                                    .in(SysUser::getId, distinct.subList(i, Math.min(i + 500, distinct.size()))))
                    .forEach(u -> result.put(u.getId(), u.getOrgId() == null ? 0L : u.getOrgId()));
        }
        return result;
    }

    /**
     * 会话统计：两端在线/签发计数与占比。
     */
    public SessionStatsResult stats() {
        // 1. 分别统计两端在线与签发
        long adminOnline = registry.countOnline(SessionRegistry.REALM_ADMIN);
        long bizOnline = registry.countOnline(SessionRegistry.REALM_BIZ);
        long onlineTotal = adminOnline + bizOnline;
        long issuedTotal =
                registry.issuedTotal(SessionRegistry.REALM_ADMIN)
                        + registry.issuedTotal(SessionRegistry.REALM_BIZ);
        long issued1h =
                registry.issuedSince(SessionRegistry.REALM_ADMIN, now() - 3600)
                        + registry.issuedSince(SessionRegistry.REALM_BIZ, now() - 3600);
        // 2. 占比（按在线 token）
        long adminPct = onlineTotal > 0 ? adminOnline * 100 / onlineTotal : 0;
        // 3. 组装响应
        SessionStatsResult resp = new SessionStatsResult();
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
    public SessionTokensResult tokens(SessionTokensParam query) {
        // 1. 校验 realm 与目标用户；biz 须门户用户分页权限，admin 目标须在数据范围内
        String realm = requireRealm(query.getRealm());
        long userId = query.getUser_id();
        assertSessionTargetAccess(realm, userId);
        // 2. 过滤该用户条目并脱敏展示
        List<SessionTokenResult> items = new ArrayList<>();
        for (SessionRegistry.TokenEntry entry : registry.listOnline(realm)) {
            if (entry.userId() != userId) {
                continue;
            }
            SessionTokenResult item = new SessionTokenResult();
            item.setId(entry.handle());
            item.setMasked(SessionRegistry.maskToken(entry.token()));
            item.setIp(entry.ip());
            item.setUserAgent(entry.userAgent());
            item.setLoginAt(SessionRegistry.formatLoginAt(entry.loginAt()));
            items.add(item);
        }
        SessionTokensResult resp = new SessionTokensResult();
        resp.setItems(items);
        return resp;
    }

    /**
     * 踢出会话：需二次确认；admin 端同时注销 Sa-Token。
     */
    public void kick(SessionKickParam req) {
        // 1. 二次确认票据（一次性）
        long operator = CurrentUser.userId();
        reauthSupport.require(operator);
        String realm = requireRealm(req.getRealm());
        long userId = req.getUserId();
        // 2. 保护：内置账号与本人不可踢
        if (userId == 1L || userId == operator) {
            throw BizException.badRequest("内置账号与当前登录会话不允许强退");
        }
        // 2.5 会话目标访问校验：biz 须门户用户分页权限；admin 目标须在数据范围内
        assertSessionTargetAccess(realm, userId);
        // 3. 指定 token：按句柄注销；否则清空该用户全部
        if (StrUtil.isNotBlank(req.getTokenId())) {
            SessionRegistry.TokenEntry removed = registry.removeByHandle(realm, req.getTokenId().trim());
            if (removed != null && SessionRegistry.REALM_ADMIN.equals(realm)) {
                sessionMetaStore.delete(removed.token());
                SaTokenKits.SYSTEM.logoutByTokenValue(removed.token());
            }
            return;
        }
        List<SessionRegistry.TokenEntry> removed = registry.clearUser(realm, userId);
        if (SessionRegistry.REALM_ADMIN.equals(realm)) {
            for (SessionRegistry.TokenEntry entry : removed) {
                sessionMetaStore.delete(entry.token());
                SaTokenKits.SYSTEM.logoutByTokenValue(entry.token());
            }
        }
    }

    /**
     * 会话目标访问校验：biz 须门户用户分页权限；admin 目标用户须在操作者数据范围内（对齐 gozero assertSessionTargetAccess）。
     */
    private void assertSessionTargetAccess(String realm, long targetUserId) {
        if (SessionRegistry.REALM_BIZ.equals(realm)) {
            if (!SaTokenKits.SYSTEM.hasPermission(Perm.BIZ_USER_PAGE)) {
                throw BizException.forbidden("无门户会话管理权限");
            }
            return;
        }
        // admin：目标用户须在操作者数据范围内
        long operator = CurrentUser.userId();
        SysUser target = userMapper.selectById(targetUserId);
        if (target == null) {
            throw BizException.of(404, "用户不存在");
        }
        dataScopeSupport.assertAllowUser(
                dataScopeSupport.resolve(operator),
                operator,
                targetUserId,
                target.getOrgId() == null ? 0 : target.getOrgId());
    }

    private String requireRealm(String raw) {
        String realm = StrUtil.trimToEmpty(raw);
        if (!SessionRegistry.REALM_ADMIN.equals(realm) && !SessionRegistry.REALM_BIZ.equals(realm)) {
            throw BizException.badRequest("realm 仅支持 admin 或 biz");
        }
        return realm;
    }

    private long now() {
        return System.currentTimeMillis() / 1000;
    }

    private SessionResult toSessionItem(SessionRegistry.OnlineAgg agg, String realm) {
        SessionResult item = new SessionResult();
        item.setUserId(agg.userId());
        item.setUsername(agg.username());
        item.setNickname(agg.nickname());
        item.setIp(agg.ip());
        item.setLocation("-");
        item.setLoginAt(SessionRegistry.formatLoginAt(agg.loginAt()));
        item.setTokenCount(String.valueOf(agg.tokenCount()));
        item.setRealm(realm);
        return item;
    }

}
