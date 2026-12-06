package com.jiangbyte.light.system.core.support;

import cn.hutool.captcha.CircleCaptcha;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import java.io.ByteArrayOutputStream;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/** 图形验证码：hutool 生成 + Redis 存储，一次性校验。 */
@Component
@RequiredArgsConstructor
public class CaptchaSupport {
  private static final String KEY_PREFIX = "light:captcha:";
  private final StringRedisTemplate redis;
  private final AppConfigSupport appConfig;

  /** 签发验证码：返回 [captchaId, dataUrl]。 */
  public String[] issue() {
    int length = Math.min(Math.max(appConfig.getInt("captcha.length", 4), 3), 8);
    long ttl = Math.min(Math.max(appConfig.getInt("captcha.ttl_seconds", 120), 10), 600);
    CircleCaptcha captcha = new CircleCaptcha(120, 44, length, 2);
    String captchaId = IdUtil.fastSimpleUUID();
    redis
        .opsForValue()
        .set(KEY_PREFIX + captchaId, captcha.getCode().toLowerCase(), Duration.ofSeconds(ttl));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    captcha.write(out);
    String image = "data:image/png;base64," + Base64.encode(out.toByteArray());
    return new String[] {captchaId, image};
  }

  /** 校验并消费验证码。 */
  public boolean verify(String captchaId, String code) {
    if (StrUtil.isBlank(captchaId) || StrUtil.isBlank(code)) {
      return false;
    }
    String key = KEY_PREFIX + captchaId.trim();
    String answer = redis.opsForValue().get(key);
    if (answer == null) {
      return false;
    }
    redis.delete(key);
    return answer.equalsIgnoreCase(code.trim());
  }
}
