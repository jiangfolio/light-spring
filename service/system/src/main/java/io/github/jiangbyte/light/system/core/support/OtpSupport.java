package io.github.jiangbyte.light.system.core.support;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import java.time.Duration;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/** 邮箱验证码（OTP）：Redis 存储 + 发送节流；邮件投递为演示桩（记日志）。 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OtpSupport {

  /** OTP 使用场景。 */
  public static final String SCENE_LOGIN = "login";

  public static final String SCENE_BIND = "bind";

  private static final Pattern EMAIL_PATTERN =
      Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
  private static final String CODE_PREFIX = "light:otp:code:";
  private static final String SEND_AT_PREFIX = "light:otp:sendat:";

  private final StringRedisTemplate redis;
  private final AppConfigSupport appConfig;

  /** 归一化邮箱：去空白、转小写。 */
  public static String normalizeEmail(String raw) {
    return raw == null ? "" : raw.trim().toLowerCase();
  }

  /** 校验邮箱格式。 */
  public static boolean validEmail(String email) {
    return StrUtil.isNotBlank(email) && EMAIL_PATTERN.matcher(email).matches();
  }

  /** 发送验证码：节流校验 → 生成 → 落 Redis → 投递（桩）。 */
  public void send(String scene, String email) {
    // 1. 节流：同一场景同一邮箱在最小间隔内只发一次
    String sendAtKey = SEND_AT_PREFIX + scene + ":" + email;
    if (Boolean.TRUE.equals(redis.hasKey(sendAtKey))) {
      throw io.github.jiangbyte.light.common.exception.BizException.badRequest("发送过于频繁，请稍后再试");
    }
    // 2. 生成指定位数验证码
    int length = Math.min(Math.max(appConfig.getInt("otp.email_length", 6), 4), 10);
    long ttl = Math.min(Math.max(appConfig.getInt("otp.email_ttl_seconds", 300), 60), 1800);
    long interval = Math.min(Math.max(appConfig.getInt("otp.send_interval_seconds", 60), 5), 3600);
    String code = RandomUtil.randomNumbers(length);
    // 3. 验证码与发送时间戳落 Redis，均带过期
    redis.opsForValue().set(CODE_PREFIX + scene + ":" + email, code, Duration.ofSeconds(ttl));
    redis
        .opsForValue()
        .set(sendAtKey, String.valueOf(System.currentTimeMillis()), Duration.ofSeconds(interval));
    // 4. 邮件投递演示桩：真实环境替换为邮件服务调用
    log.info("[EMAIL-STUB] 发送邮箱验证码 scene={} email={} code={}", scene, email, code);
  }

  /** 校验验证码：一次性消费。 */
  public boolean verify(String scene, String email, String code) {
    // 1. 参数齐全才进 Redis
    if (StrUtil.isBlank(code)) {
      return false;
    }
    String key = CODE_PREFIX + scene + ":" + email;
    String expect = redis.opsForValue().get(key);
    if (expect == null) {
      return false;
    }
    // 2. 先删再比，保证一次性
    redis.delete(key);
    return expect.equals(code.trim());
  }
}
