package io.github.jiangbyte.light.infrastructure.cache;

import java.util.List;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

/**
 * Redis 原子脚本工具：比较并删除（仅匹配才删）。
 *
 * <p>对齐 gozero otp.luaCompareDel / captcha：校验一次性验证码时先比对、仅匹配才删除， 避免「先删后比」被错误猜测烧掉有效码。
 */
public final class RedisScripts {

    /**
     * 忽略大小写：值等于 ARGV[1] 才删除。返回 1=匹配已删，0=不存在，-1=不匹配。
     */
    private static final DefaultRedisScript<Long> COMPARE_DELETE_CI =
            new DefaultRedisScript<>(
                    "local v = redis.call('GET', KEYS[1])\n"
                            + "if not v then return 0 end\n"
                            + "if string.lower(v) ~= string.lower(ARGV[1]) then return -1 end\n"
                            + "redis.call('DEL', KEYS[1])\n"
                            + "return 1",
                    Long.class);

    /**
     * 区分大小写：值等于 ARGV[1] 才删除。返回 1=匹配已删，0=不存在，-1=不匹配。
     */
    private static final DefaultRedisScript<Long> COMPARE_DELETE_CS =
            new DefaultRedisScript<>(
                    "local v = redis.call('GET', KEYS[1])\n"
                            + "if not v then return 0 end\n"
                            + "if v ~= ARGV[1] then return -1 end\n"
                            + "redis.call('DEL', KEYS[1])\n"
                            + "return 1",
                    Long.class);

    private RedisScripts() {
    }

    /**
     * 比较并删除：值等于 expected 时原子删除并返回 true；键不存在或不匹配返回 false（不删）。
     *
     * @param caseInsensitive 是否忽略大小写（验证码/OTP 场景传 true）
     */
    public static boolean compareAndDelete(
            StringRedisTemplate redis, String key, String expected, boolean caseInsensitive) {
        if (redis == null || key == null || expected == null) {
            return false;
        }
        Long r =
                redis.execute(
                        caseInsensitive ? COMPARE_DELETE_CI : COMPARE_DELETE_CS, List.of(key), expected);
        return r != null && r == 1L;
    }
}
