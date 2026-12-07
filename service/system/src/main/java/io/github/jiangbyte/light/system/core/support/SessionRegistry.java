package io.github.jiangbyte.light.system.core.support;

import cn.dev33.satoken.SaManager;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/** 在线会话登记：token 摘要入 Redis，供会话管理列表与踢下线使用。 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SessionRegistry {

  public static final String REALM_ADMIN = "admin";
  public static final String REALM_BIZ = "biz";

  private static final String TOKEN_KEY = "light:session:%s:token:%s";
  private static final String USER_KEY = "light:session:%s:user:%d";
  private static final String ISSUED_KEY = "light:session:%s:issued";
  private static final String ONLINE_KEY = "light:session:%s:online";

  private final StringRedisTemplate redis;
  private final ObjectMapper objectMapper;

  /** 登录成功后登记会话。 */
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
      // 3. 签发索引入 ZSET；在线计数带会话 TTL，避免裸 INCR 永不过期
      redis.opsForZSet().add(issuedKey(realm), handle, loginAtEpochSec);
      bumpOnline(realm, ttl);
    } catch (Exception ex) {
      log.error("登记会话失败 realm={} user={}", realm, username, ex);
    }
  }

  public void removeByToken(String realm, String rawToken) {
    removeByHandle(realm, DigestUtil.sha256Hex(rawToken));
  }

  /** 按句柄移除会话并维护在线计数 / 签发索引（对齐 gozero ZREM issued）。 */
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
        decrementOnline(realm);
      }
    }
    return entry;
  }

  /**
   * 并发会话上限：超出时按 loginAt 踢掉最旧会话（保留当前 token）。
   *
   * @return 被踢下线的会话（含原始 token，便于 StpUtil 注销）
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

  /** 清空某用户全部会话（逐条走 removeByHandle，确保签发 ZSET 同步 ZREM）。 */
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
    return removed;
  }

  /** 扫描当前 realm 在线会话。 */
  public List<TokenEntry> listOnline(String realm) {
    String pattern = "light:session:" + realm + ":token:*";
    List<String> keys =
        redis.execute(
            (RedisCallback<List<String>>)
                connection -> {
                  List<String> out = new ArrayList<>();
                  try (Cursor<byte[]> cursor =
                      connection
                          .keyCommands()
                          .scan(ScanOptions.scanOptions().match(pattern).count(500L).build())) {
                    while (cursor.hasNext()) {
                      out.add(new String(cursor.next(), StandardCharsets.UTF_8));
                    }
                  }
                  return out;
                });
    if (keys == null || keys.isEmpty()) {
      return List.of();
    }
    List<TokenEntry> entries = new ArrayList<>(keys.size());
    for (String key : keys) {
      String raw = redis.opsForValue().get(key);
      TokenEntry entry = raw == null ? null : readEntry(raw);
      if (entry != null) {
        entries.add(entry);
      }
    }
    return entries;
  }

  public long countOnline(String realm) {
    String value = redis.opsForValue().get(onlineKey(realm));
    return value == null ? 0L : Long.parseLong(value);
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

  /** 在线计数 +1，并刷新为会话 TTL，避免裸计数键永驻。 */
  private void bumpOnline(String realm, long ttlSeconds) {
    String key = onlineKey(realm);
    redis.opsForValue().increment(key);
    long ttl = Math.max(ttlSeconds, 60L);
    redis.expire(key, Duration.ofSeconds(ttl));
  }

  /** 在线计数 -1；归零则删除键，否则刷新 TTL（对齐会话超时）。 */
  private void decrementOnline(String realm) {
    String key = onlineKey(realm);
    Long value = redis.opsForValue().decrement(key);
    if (value == null || value <= 0L) {
      redis.delete(key);
      return;
    }
    long ttl = Math.max(SaManager.getConfig().getTimeout(), 60L);
    redis.expire(key, Duration.ofSeconds(ttl));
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

  private String onlineKey(String realm) {
    return String.format(ONLINE_KEY, realm);
  }

  /** epoch 秒 → LocalDateTime（JSON 由 Jackson 格式化）。 */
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
      long loginAt) {}
}
