package io.github.jiangbyte.light.system.modular.session.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.system.core.support.AdminSessionMetaStore;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.system.core.support.DataScopeSupport;
import io.github.jiangbyte.light.common.util.IdUtil;
import io.github.jiangbyte.light.common.page.PageQuery;
import io.github.jiangbyte.light.system.core.support.ReauthSupport;
import io.github.jiangbyte.light.system.core.support.SessionRegistry;
import io.github.jiangbyte.light.system.modular.session.dto.SessionDtos.SessionItem;
import io.github.jiangbyte.light.system.modular.session.dto.SessionDtos.SessionKickReq;
import io.github.jiangbyte.light.system.modular.session.dto.SessionDtos.SessionPageQuery;
import io.github.jiangbyte.light.system.modular.session.dto.SessionDtos.SessionStatsResp;
import io.github.jiangbyte.light.system.modular.session.dto.SessionDtos.SessionTokenItem;
import io.github.jiangbyte.light.system.modular.session.dto.SessionDtos.SessionTokensQuery;
import io.github.jiangbyte.light.system.modular.session.dto.SessionDtos.SessionTokensResp;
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

/** 在线会话管理：基于登记簿分页/统计/令牌/强退。 admin 端强退同时注销 Sa-Token；biz 端登记簿由 portal 服务维护（本服务踢出仅摘登记）。 */
@Service
@RequiredArgsConstructor
public class SessionManageService {

  private final SessionRegistry registry;
  private final ReauthSupport reauthSupport;
  private final DataScopeSupport dataScopeSupport;
  private final SysUserMapper userMapper;
  private final AdminSessionMetaStore sessionMetaStore;

  /** 在线用户聚合分页（realm 必填；username 模糊；admin 受数据范围约束）。 */
  public PageResult<SessionItem> page(SessionPageQuery query) {
    // 1. realm 校验：缺省或非法直接业务错误
    String realm = requireRealm(query.getRealm());
    var page = PageQuery.of(query.getPage(), query.getPage_size());
    // 2. 枚举该端侧在线条目并按用户聚合
    List<SessionRegistry.TokenEntry> entries = registry.listOnline(realm);
    Map<Long, Aggregated> byUser = new HashMap<>();
    for (SessionRegistry.TokenEntry entry : entries) {
      if (StrUtil.isNotBlank(query.getUsername())
          && !entry.username().contains(query.getUsername())
          && !entry.nickname().contains(query.getUsername())) {
        continue;
      }
      Aggregated agg =
          byUser.computeIfAbsent(
              entry.userId(),
              key -> {
                Aggregated created = new Aggregated();
                created.userId = key;
                return created;
              });
      agg.username = entry.username();
      agg.nickname = entry.nickname();
      agg.ip = entry.ip();
      agg.loginAt = agg.loginAt == 0 ? entry.loginAt() : Math.min(agg.loginAt, entry.loginAt());
      agg.tokenCount++;
    }
    // 3. admin：非全局按数据范围过滤（用库中 org_id 覆盖）
    List<Aggregated> visible = new ArrayList<>(byUser.values());
    if (SessionRegistry.REALM_ADMIN.equals(realm)) {
      visible = filterByDataScope(visible);
    }
    // 4. 按登录时间倒序后内存分页（会话规模受登记簿约束）
    List<SessionItem> all =
        visible.stream()
            .map(agg -> toSessionItem(agg, realm))
            .sorted(Comparator.comparing(SessionItem::getLoginAt).reversed())
            .toList();
    int from = (int) Math.min((page.page() - 1) * page.pageSize(), all.size());
    int to = (int) Math.min(from + page.pageSize(), all.size());
    return PageResult.of(all.subList(from, to), page.page(), page.pageSize(), all.size());
  }

  /** 按操作者数据范围过滤在线用户（Self 仅本人；组织集合看 org_id）。 */
  private List<Aggregated> filterByDataScope(List<Aggregated> users) {
    long opId = CurrentUser.userId();
    DataScopeSupport.DataScopeResult scope = dataScopeSupport.resolve(opId);
    if (scope instanceof DataScopeSupport.DataScopeResult.All) {
      return users;
    }
    Map<Long, Long> orgByUid = loadOrgIds(users.stream().map(u -> u.userId).toList());
    List<Aggregated> filtered = new ArrayList<>();
    for (Aggregated agg : users) {
      long orgId = orgByUid.getOrDefault(agg.userId, 0L);
      try {
        dataScopeSupport.assertAllowUser(scope, opId, agg.userId, orgId);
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

  /** 会话统计：两端在线/签发计数与占比。 */
  public SessionStatsResp stats() {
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

  /** 某用户在线 Token 列表（句柄为 SHA-256，不回传明文）。 */
  public SessionTokensResp tokens(SessionTokensQuery query) {
    // 1. 校验 realm 与目标用户
    String realm = requireRealm(query.getRealm());
    long userId = IdUtil.requireLong(query.getUser_id(), "user_id");
    // 2. 过滤该用户条目并脱敏展示
    List<SessionTokenItem> items = new ArrayList<>();
    for (SessionRegistry.TokenEntry entry : registry.listOnline(realm)) {
      if (entry.userId() != userId) {
        continue;
      }
      SessionTokenItem item = new SessionTokenItem();
      item.setId(entry.handle());
      item.setMasked(SessionRegistry.maskToken(entry.token()));
      item.setIp(entry.ip());
      item.setUserAgent(entry.userAgent());
      item.setLoginAt(SessionRegistry.formatLoginAt(entry.loginAt()));
      items.add(item);
    }
    SessionTokensResp resp = new SessionTokensResp();
    resp.setItems(items);
    return resp;
  }

  /** 踢出会话：需二次确认；admin 端同时注销 Sa-Token。 */
  public void kick(SessionKickReq req) {
    // 1. 二次确认票据（一次性）
    long operator = CurrentUser.userId();
    reauthSupport.require(operator);
    String realm = requireRealm(req.getRealm());
    long userId = IdUtil.requireLong(req.getUserId(), "user_id");
    // 2. 保护：内置账号与本人不可踢
    if (userId == 1L || userId == operator) {
      throw BizException.badRequest("内置账号与当前登录会话不允许强退");
    }
    // 2.5 admin 端：目标用户须在数据范围内（对齐 gozero assertSessionTargetAccess）
    if (SessionRegistry.REALM_ADMIN.equals(realm)) {
      SysUser target = userMapper.selectById(userId);
      if (target == null) {
        throw BizException.of(404, "用户不存在");
      }
      dataScopeSupport.assertAllowUser(
          dataScopeSupport.resolve(operator),
          operator,
          userId,
          target.getOrgId() == null ? 0 : target.getOrgId());
    }
    // 3. 指定 token：按句柄注销；否则清空该用户全部
    if (StrUtil.isNotBlank(req.getTokenId())) {
      SessionRegistry.TokenEntry removed = registry.removeByHandle(realm, req.getTokenId().trim());
      if (removed != null && SessionRegistry.REALM_ADMIN.equals(realm)) {
        sessionMetaStore.delete(removed.token());
        StpUtil.logoutByTokenValue(removed.token());
      }
      return;
    }
    List<SessionRegistry.TokenEntry> removed = registry.clearUser(realm, userId);
    if (SessionRegistry.REALM_ADMIN.equals(realm)) {
      for (SessionRegistry.TokenEntry entry : removed) {
        sessionMetaStore.delete(entry.token());
        StpUtil.logoutByTokenValue(entry.token());
      }
    }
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

  private SessionItem toSessionItem(Aggregated agg, String realm) {
    SessionItem item = new SessionItem();
    item.setUserId(String.valueOf(agg.userId));
    item.setUsername(agg.username);
    item.setNickname(agg.nickname);
    item.setIp(agg.ip);
    item.setLocation("-");
    item.setLoginAt(SessionRegistry.formatLoginAt(agg.loginAt));
    item.setTokenCount(String.valueOf(agg.tokenCount));
    item.setRealm(realm);
    return item;
  }

  /** 用户级聚合临时结构。 */
  private static class Aggregated {
    long userId;
    String username = "";
    String nickname = "";
    String ip = "";
    long loginAt;
    int tokenCount;
  }
}
