package io.github.jiangbyte.light.system.infrastructure.support;

import cn.dev33.satoken.SaManager;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/**
 * 在线会话登记：token 摘要入 Redis，供会话管理列表与踢下线使用。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SessionRegistry {

    public static final String REALM_ADMIN = "admin";
    public static final String REALM_BIZ = "biz";

    private static final String TOKEN_KEY = "light:session:%s:token:%s";
    private static final String USER_KEY = "light:session:%s:user:%d";
    private static final String ISSUED_KEY = "light:session:%s:issued";

    /**
     * 在线用户索引（member=userId，score=loginAt），替代全量 SCAN。
     */
    private static final String ONLINE_ZSET_KEY = "light:session:%s:online:zset";

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    /**
     * 登录成功后登记会话。
     */
    public void add(
            String realm,
            long userId,
            String username,
            String nickname,
            String ip,
            String userAgent,
            String rawToken,
            long loginAtEpochSec) {
        // 1. 以 token SHA-256 为句柄写入会话 JSON
        String handle = DigestUtil.sha256Hex(rawToken);
        TokenEntry entry =
                new TokenEntry(
                        handle,
                        rawToken,
                        userId,
                        username,
                        nickname,
                        StrUtil.blankToDefault(ip, ""),
                        StrUtil.blankToDefault(userAgent, ""),
                        loginAtEpochSec);
        long ttl = Math.max(SaManager.getConfig().getTimeout(), 60L);
        // 2. 写入 Redis（失败只记日志，不阻断登录）
        try {
            redis
                    .opsForValue()
                    .set(
                            tokenKey(realm, handle),
                            objectMapper.writeValueAsString(entry),
                            Duration.ofSeconds(ttl));
            redis.opsForSet().add(userKey(realm, userId), handle);
            redis.expire(userKey(realm, userId), Duration.ofSeconds(ttl));
            // 3. 签发索引入 ZSET；在线用户索引按 loginAt 排序；在线计数带会话 TTL
            redis.opsForZSet().add(issuedKey(realm), handle, loginAtEpochSec);
            redis.opsForZSet().add(onlineZSet(realm), String.valueOf(userId), loginAtEpochSec);
        } catch (Exception ex) {
            log.error("登记会话失败 realm={} user={}", realm, username, ex);
        }
    }

    public void removeByToken(String realm, String rawToken) {
        removeByHandle(realm, DigestUtil.sha256Hex(rawToken));
    }

    /**
     * 按句柄移除会话并维护在线计数 / 签发索引（对齐 gozero ZREM issued）。
     */
    public TokenEntry removeByHandle(String realm, String handle) {
        // 1. 无论 token 是否仍在，先从签发 ZSET 摘掉，避免索引无界膨胀
        redis.opsForZSet().remove(issuedKey(realm), handle);
        String raw = redis.opsForValue().get(tokenKey(realm, handle));
        if (raw == null) {
            return null;
        }
        // 2. 删 token、从用户集合摘除，并下调在线计数
        TokenEntry entry = readEntry(raw);
        redis.delete(tokenKey(realm, handle));
        if (entry != null) {
            Long removed = redis.opsForSet().remove(userKey(realm, entry.userId()), handle);
            if (removed != null && removed > 0L) {
                // 用户已无在线 token：从在线索引摘除
                Long remain = redis.opsForSet().size(userKey(realm, entry.userId()));
                if (remain == null || remain <= 0L) {
                    redis.opsForZSet().remove(onlineZSet(realm), String.valueOf(entry.userId()));
                }
            }
        }
        return entry;
    }

    /**
     * 并发会话上限：超出时按 loginAt 踢掉最旧会话（保留当前 token）。
     *
     * @return 被踢下线的会话（含原始 token，便于 SaTokenKits.SYSTEM 注销）
     */
    public List<TokenEntry> enforceMaxSessions(
            String realm, long userId, int max, String keepRawToken) {
        if (max <= 0) {
            return List.of();
        }
        Set<String> handles = redis.opsForSet().members(userKey(realm, userId));
        if (handles == null || handles.size() <= max) {
            return List.of();
        }
        String keepHandle = StrUtil.isBlank(keepRawToken) ? "" : DigestUtil.sha256Hex(keepRawToken);
        List<TokenEntry> entries = new ArrayList<>();
        for (String handle : handles) {
            String raw = redis.opsForValue().get(tokenKey(realm, handle));
            TokenEntry entry = raw == null ? null : readEntry(raw);
            if (entry != null) {
                entries.add(entry);
            }
        }
        entries.sort(java.util.Comparator.comparingLong(TokenEntry::loginAt));
        List<TokenEntry> kicked = new ArrayList<>();
        int overflow = entries.size() - max;
        for (TokenEntry entry : entries) {
            if (overflow <= 0) {
                break;
            }
            if (entry.handle().equals(keepHandle)) {
                continue;
            }
            TokenEntry removed = removeByHandle(realm, entry.handle());
            if (removed != null) {
                kicked.add(removed);
                overflow--;
            }
        }
        return kicked;
    }

    /**
     * 清空某用户全部会话（逐条走 removeByHandle，确保签发 ZSET 同步 ZREM）。
     */
    public List<TokenEntry> clearUser(String realm, long userId) {
        List<TokenEntry> removed = new ArrayList<>();
        Set<String> handles = redis.opsForSet().members(userKey(realm, userId));
        if (handles != null) {
            for (String handle : handles) {
                // 1. 即使 token 已过期，removeByHandle 仍会 ZREM issued，避免残留
                TokenEntry entry = removeByHandle(realm, handle);
                if (entry != null) {
                    removed.add(entry);
                }
            }
        }
        redis.delete(userKey(realm, userId));
        redis.opsForZSet().remove(onlineZSet(realm), String.valueOf(userId));
        return removed;
    }

    /**
     * 枚举当前 realm 在线会话（基于在线用户索引，避免全量 SCAN）。
     */
    public List<TokenEntry> listOnline(String realm) {
        Set<String> userIds = redis.opsForZSet().reverseRange(onlineZSet(realm), 0, -1);
        List<TokenEntry> entries = new ArrayList<>();
        if (userIds == null || userIds.isEmpty()) {
            return entries;
        }
        for (String uidStr : userIds) {
            long uid;
            try {
                uid = Long.parseLong(uidStr);
            } catch (NumberFormatException ex) {
                redis.opsForZSet().remove(onlineZSet(realm), uidStr);
                continue;
            }
            Set<String> handles = redis.opsForSet().members(userKey(realm, uid));
            if (handles == null || handles.isEmpty()) {
                // 索引残留（会话已全部过期）：惰性摘除
                redis.opsForZSet().remove(onlineZSet(realm), uidStr);
                continue;
            }
            for (String handle : handles) {
                String raw = redis.opsForValue().get(tokenKey(realm, handle));
                TokenEntry entry = raw == null ? null : readEntry(raw);
                if (entry != null) {
                    entries.add(entry);
                }
            }
        }
        return entries;
    }

    /**
     * 在线 token 总数：对在线用户逐一 SCARD 求和（对齐 gozero CountOnlineTokens，避免裸计数漂移）。
     */
    public long countOnline(String realm) {
        Set<String> userIds = redis.opsForZSet().reverseRange(onlineZSet(realm), 0, -1);
        if (userIds == null || userIds.isEmpty()) {
            return 0L;
        }
        long total = 0L;
        for (String uidStr : userIds) {
            Long uid = parseLongOrNull(uidStr);
            if (uid == null) {
                redis.opsForZSet().remove(onlineZSet(realm), uidStr);
                continue;
            }
            Long n = redis.opsForSet().size(userKey(realm, uid));
            if (n == null || n <= 0) {
                redis.opsForZSet().remove(onlineZSet(realm), uidStr);
                continue;
            }
            total += n;
        }
        return total;
    }

    /**
     * 在线用户聚合（单个用户的多 token 合并）。
     */
    public record OnlineAgg(
            long userId, String username, String nickname, String ip, long loginAt, int tokenCount) {
    }

    /**
     * 在线用户分页结果。
     */
    public record OnlinePage(List<OnlineAgg> items, long total) {
    }

    /**
     * 分页列出在线用户聚合（对齐 gozero PageOnlineUsers）：无关键字走 ZSET 分页，有关键字先全量过滤再切页。
     */
    public OnlinePage pageOnlineUsers(String realm, long offset, long limit, String keyword) {
        long safeOffset = Math.max(offset, 0);
        long safeLimit = limit > 0 ? limit : 20;
        String kw = keyword == null ? "" : keyword.trim();
        if (kw.isEmpty()) {
            Long card = redis.opsForZSet().zCard(onlineZSet(realm));
            long total = card == null ? 0L : card;
            if (safeOffset >= total) {
                return new OnlinePage(List.of(), total);
            }
            Set<String> ids =
                    redis
                            .opsForZSet()
                            .reverseRange(onlineZSet(realm), safeOffset, safeOffset + safeLimit - 1);
            List<OnlineAgg> items = new ArrayList<>();
            if (ids != null) {
                for (String uidStr : ids) {
                    Long uid = parseLongOrNull(uidStr);
                    if (uid == null) {
                        redis.opsForZSet().remove(onlineZSet(realm), uidStr);
                        continue;
                    }
                    OnlineAgg agg = aggregateUser(realm, uid);
                    if (agg != null) {
                        items.add(agg);
                    }
                }
            }
            return new OnlinePage(items, total);
        }
        // 关键字：全量聚合后过滤再切页
        List<OnlineAgg> filtered =
                aggregateOnlineUsers(realm).stream()
                        .filter(a -> a.username().contains(kw) || a.nickname().contains(kw))
                        .toList();
        int from = (int) Math.min(safeOffset, filtered.size());
        int to = (int) Math.min(from + safeLimit, filtered.size());
        return new OnlinePage(new ArrayList<>(filtered.subList(from, to)), filtered.size());
    }

    /**
     * 全量在线用户聚合（供数据范围过滤场景使用）。
     */
    public List<OnlineAgg> aggregateOnlineUsers(String realm) {
        Set<String> userIds = redis.opsForZSet().reverseRange(onlineZSet(realm), 0, -1);
        List<OnlineAgg> out = new ArrayList<>();
        if (userIds == null) {
            return out;
        }
        for (String uidStr : userIds) {
            Long uid = parseLongOrNull(uidStr);
            if (uid == null) {
                redis.opsForZSet().remove(onlineZSet(realm), uidStr);
                continue;
            }
            OnlineAgg agg = aggregateUser(realm, uid);
            if (agg != null) {
                out.add(agg);
            }
        }
        return out;
    }

    /**
     * 聚合单用户：取最新登录 token 的用户信息 + 有效 token 数；无有效 token 则摘索引。
     */
    private OnlineAgg aggregateUser(String realm, long userId) {
        Set<String> handles = redis.opsForSet().members(userKey(realm, userId));
        if (handles == null || handles.isEmpty()) {
            redis.opsForZSet().remove(onlineZSet(realm), String.valueOf(userId));
            return null;
        }
        TokenEntry best = null;
        int count = 0;
        for (String handle : handles) {
            String raw = redis.opsForValue().get(tokenKey(realm, handle));
            TokenEntry entry = raw == null ? null : readEntry(raw);
            if (entry == null) {
                redis.opsForSet().remove(userKey(realm, userId), handle);
                continue;
            }
            count++;
            if (best == null || entry.loginAt() > best.loginAt()) {
                best = entry;
            }
        }
        if (best == null) {
            redis.opsForZSet().remove(onlineZSet(realm), String.valueOf(userId));
            return null;
        }
        return new OnlineAgg(
                userId, best.username(), best.nickname(), best.ip(), best.loginAt(), count);
    }

    private static Long parseLongOrNull(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public long issuedTotal(String realm) {
        Long size = redis.opsForZSet().zCard(issuedKey(realm));
        return size == null ? 0L : size;
    }

    public long issuedSince(String realm, long sinceEpochSec) {
        Long count = redis.opsForZSet().count(issuedKey(realm), sinceEpochSec, Double.MAX_VALUE);
        return count == null ? 0L : count;
    }

    private TokenEntry readEntry(String raw) {
        try {
            return objectMapper.readValue(raw, TokenEntry.class);
        } catch (Exception ex) {
            log.warn("解析会话条目失败: {}", StrUtil.maxLength(raw, 100));
            return null;
        }
    }

    private String tokenKey(String realm, String handle) {
        return String.format(TOKEN_KEY, realm, handle);
    }

    private String userKey(String realm, long userId) {
        return String.format(USER_KEY, realm, userId);
    }

    private String issuedKey(String realm) {
        return String.format(ISSUED_KEY, realm);
    }

    private String onlineZSet(String realm) {
        return String.format(ONLINE_ZSET_KEY, realm);
    }

    /**
     * epoch 秒 → LocalDateTime（JSON 由 Jackson 格式化）。
     */
    public static LocalDateTime formatLoginAt(long epochSec) {
        return LocalDateTime.ofInstant(Instant.ofEpochSecond(epochSec), ZoneId.systemDefault());
    }

    public static String maskToken(String rawToken) {
        if (StrUtil.isBlank(rawToken)) {
            return "";
        }
        if (rawToken.length() <= 8) {
            return "****";
        }
        return rawToken.substring(0, 4) + "****" + rawToken.substring(rawToken.length() - 4);
    }

    public record TokenEntry(
            String handle,
            String token,
            long userId,
            String username,
            String nickname,
            String ip,
            String userAgent,
            long loginAt) {
    }
}
