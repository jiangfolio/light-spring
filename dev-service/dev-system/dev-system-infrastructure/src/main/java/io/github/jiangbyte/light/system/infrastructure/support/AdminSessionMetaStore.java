package io.github.jiangbyte.light.system.infrastructure.support;

import cn.hutool.core.util.StrUtil;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;
import io.github.jiangbyte.light.system.domain.session.enums.SessionRealm;

/**
 * 管理端会话元数据，供空闲超时与 e2e 探测。 Sa-Token 仍负责鉴权；本存储只维护 last_active_at
 * 等旁路字段。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminSessionMetaStore {

    private static final String KEY_PREFIX = "app:admin:auth:token:";

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final AppConfigSupport appConfig;

    /**
     * 登录成功后写入会话元数据。
     */
    public void put(
            String rawToken,
            long userId,
            String username,
            String nickname,
            String orgId,
            String ip,
            String userAgent,
            long loginAtEpochSec,
            long ttlSeconds) {
        if (StrUtil.isBlank(rawToken)) {
            return;
        }
        long now = loginAtEpochSec > 0 ? loginAtEpochSec : System.currentTimeMillis() / 1000;
        long ttl = Math.max(ttlSeconds, 60L);
        Map<String, Object> info = new HashMap<>();
        info.put("user_id", String.valueOf(userId));
        info.put("username", StrUtil.blankToDefault(username, ""));
        info.put("nickname", StrUtil.blankToDefault(nickname, ""));
        info.put("org_id", StrUtil.blankToDefault(orgId, ""));
        info.put("realm", SessionRealm.ADMIN.code());
        info.put("ip", StrUtil.blankToDefault(ip, ""));
        info.put("user_agent", StrUtil.blankToDefault(userAgent, ""));
        info.put("login_at", now);
        info.put("last_active_at", now);
        info.put("expire_at", now + ttl);
        try {
            redis
                    .opsForValue()
                    .set(key(rawToken), objectMapper.writeValueAsString(info), Duration.ofSeconds(ttl));
        } catch (Exception ex) {
            log.error("写入会话元数据失败 user={}", username, ex);
        }
    }

    /**
     * 登出 / 踢下线时删除。
     */
    public void delete(String rawToken) {
        if (StrUtil.isBlank(rawToken)) {
            return;
        }
        try {
            redis.delete(key(rawToken));
        } catch (Exception ex) {
            log.warn("删除会话元数据失败: {}", ex.getMessage());
        }
    }

    /**
     * 校验空闲超时；超时返回 true（调用方应注销并 401）。 未超时则按需滑动更新 last_active_at。
     */
    public boolean isIdleExpiredAndTouch(String rawToken) {
        if (StrUtil.isBlank(rawToken)) {
            return false;
        }
        int idle = appConfig.getInt("auth.idle_timeout_seconds", 0);
        if (idle <= 0) {
            return false;
        }
        String raw = redis.opsForValue().get(key(rawToken));
        if (StrUtil.isBlank(raw)) {
            // 无旁路元数据时不拦截（兼容旧 token）；登录后会写入
            return false;
        }
        try {
            JsonNode node = objectMapper.readTree(raw);
            long now = System.currentTimeMillis() / 1000;
            long last = node.path("last_active_at").asLong(0);
            if (last <= 0) {
                last = node.path("login_at").asLong(0);
            }
            if (last > 0 && now - last >= idle) {
                redis.delete(key(rawToken));
                return true;
            }
            // 滑动续期（≥60s 才写，降写放大）
            if ((now - last >= 60 || node.path("last_active_at").asLong(0) == 0)
                    && node instanceof ObjectNode mutable) {
                mutable.put("last_active_at", now);
                long expireAt = node.path("expire_at").asLong(0);
                long ttl = expireAt > now ? expireAt - now : idle;
                if (idle > 0 && idle < ttl) {
                    ttl = idle;
                }
                if (ttl <= 0) {
                    redis.delete(key(rawToken));
                    return true;
                }
                redis
                        .opsForValue()
                        .set(key(rawToken), objectMapper.writeValueAsString(mutable), Duration.ofSeconds(ttl));
            }
        } catch (Exception ex) {
            log.warn("校验空闲超时失败: {}", ex.getMessage());
        }
        return false;
    }

    private String key(String rawToken) {
        return KEY_PREFIX + rawToken;
    }
}
