package io.github.jiangbyte.light.portal.modular.auth.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.auth.LoginTypes;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.portal.modular.auth.dto.BindEmailConfirmReq;
import io.github.jiangbyte.light.portal.modular.auth.dto.BindEmailSendReq;
import io.github.jiangbyte.light.portal.modular.auth.dto.SendEmailCodeReq;
import io.github.jiangbyte.light.portal.modular.auth.model.CaptchaVerifier;
import io.github.jiangbyte.light.portal.modular.biz.user.entity.BizUser;
import io.github.jiangbyte.light.portal.modular.biz.user.mapper.BizUserMapper;
import java.time.Duration;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/** 门户邮箱验证码：登录发码（公开）、绑定发码与确认（需登录）。 当前无真实邮件通道，验证码以日志输出作为投递方式（演示环境约定）。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthEmailService {

  /** 邮箱登录验证码键前缀 */
  private static final String OTP_LOGIN_KEY_PREFIX = LoginTypes.PORTAL + ":otp:login:";

  /** 绑定邮箱验证码键前缀（键含用户与邮箱，防冒用他人验证码） */
  private static final String OTP_BIND_KEY_PREFIX = LoginTypes.PORTAL + ":otp:bind:";

  /** 同一目标发码间隔限流键前缀 */
  private static final String OTP_INTERVAL_KEY_PREFIX = LoginTypes.PORTAL + ":otp:interval:";

  /** 验证码有效期 */
  private static final Duration OTP_TTL = Duration.ofMinutes(5);

  /** 同一目标发码最小间隔 */
  private static final Duration SEND_INTERVAL = Duration.ofSeconds(60);

  /** 验证码位数 */
  private static final int OTP_LENGTH = 6;

  private final BizUserMapper bizUserMapper;
  private final StringRedisTemplate stringRedisTemplate;
  private final CaptchaVerifier captchaVerifier;

  /** 发送邮箱登录验证码（公开接口；未绑定邮箱静默成功，避免账号枚举）。 */
  public void sendLoginCode(SendEmailCodeReq req) {
    // 1. 图形验证码必校验（一次性，防刷）
    captchaVerifier.require(req.getCaptchaId(), req.getCaptchaCode());
    // 2. 邮箱格式校验
    String email = requireEmail(req.getEmail());
    // 3. 同一邮箱发送间隔限流（默认 60 秒）
    requireSendInterval("login", email);
    // 4. 未绑定账号静默返回（不暴露邮箱是否注册）
    BizUser user =
        bizUserMapper.selectOne(new LambdaQueryWrapper<BizUser>().eq(BizUser::getEmail, email));
    if (user == null) {
      return;
    }
    // 5. 生成验证码并写入 Redis（5 分钟有效）
    String code = issueOtp(OTP_LOGIN_KEY_PREFIX + email);
    log.info("已发送邮箱登录验证码, email={}, code={}", email, code);
  }

  /** 发送绑定邮箱验证码（需登录；邮箱被他人占用直接拒绝）。 */
  public void sendBindCode(BindEmailSendReq req) {
    // 1. 图形验证码必校验
    captchaVerifier.require(req.getCaptchaId(), req.getCaptchaCode());
    // 2. 邮箱格式校验
    String email = requireEmail(req.getEmail());
    // 3. 发码间隔限流
    requireSendInterval("bind", email);
    // 4. 邮箱占用检查：他人已绑定直接拒绝（自己重复绑定允许再次发码）
    long userId = StpUtil.getLoginIdAsLong();
    BizUser existing =
        bizUserMapper.selectOne(new LambdaQueryWrapper<BizUser>().eq(BizUser::getEmail, email));
    if (existing != null && !existing.getId().equals(userId)) {
      throw BizException.badRequest("邮箱已被其他账号绑定");
    }
    // 5. 生成验证码（键绑定当前用户与邮箱，确认时校验归属）
    String code = issueOtp(OTP_BIND_KEY_PREFIX + userId + ":" + email);
    log.info("已发送绑定邮箱验证码, userId={}, email={}, code={}", userId, email, code);
  }

  /** 确认绑定邮箱：一次性校验验证码后落库（唯一键兜底并发占用）。 */
  public void confirmBind(BindEmailConfirmReq req) {
    // 1. 邮箱格式与验证码必填
    String email = requireEmail(req.getEmail());
    if (StrUtil.isBlank(req.getOtpCode())) {
      throw BizException.badRequest("邮箱验证码不能为空");
    }
    long userId = StpUtil.getLoginIdAsLong();
    // 2. 一次性消费验证码（键含当前用户与邮箱，防冒用）
    String otpKey = OTP_BIND_KEY_PREFIX + userId + ":" + email;
    String cached = stringRedisTemplate.opsForValue().get(otpKey);
    stringRedisTemplate.delete(otpKey);
    if (cached == null || !cached.equals(req.getOtpCode().trim())) {
      throw BizException.badRequest("邮箱验证码错误或已过期");
    }
    // 3. 落库绑定（唯一键兜底：并发期被他人绑定则收敛为业务错误）
    BizUser upd = new BizUser();
    upd.setId(userId);
    upd.setEmail(email);
    upd.setUpdatedAt(LocalDateTime.now());
    try {
      bizUserMapper.updateById(upd);
    } catch (DuplicateKeyException ex) {
      throw BizException.badRequest("邮箱已被其他账号绑定");
    }
    log.info("绑定邮箱成功, userId={}, email={}", userId, email);
  }

  /** 校验邮箱格式并规整。 */
  private String requireEmail(String raw) {
    String email = StrUtil.trimToEmpty(raw);
    if (StrUtil.isBlank(email)) {
      throw BizException.badRequest("邮箱不能为空");
    }
    if (!Validator.isEmail(email)) {
      throw BizException.badRequest("邮箱格式不正确");
    }
    return email;
  }

  /** 同一场景同一邮箱的发码间隔限流。 */
  private void requireSendInterval(String scene, String email) {
    // 1. SETNX + TTL 实现最小间隔；设置失败说明仍在间隔内
    Boolean first =
        stringRedisTemplate
            .opsForValue()
            .setIfAbsent(OTP_INTERVAL_KEY_PREFIX + scene + ":" + email, "1", SEND_INTERVAL);
    if (first == null || !first) {
      throw BizException.of(429, "发送过于频繁，请稍后再试");
    }
  }

  /** 生成验证码并写入 Redis。 */
  private String issueOtp(String key) {
    // 1. 生成 6 位数字验证码
    String code = RandomUtil.randomNumbers(OTP_LENGTH);
    // 2. 写入 Redis，5 分钟有效（覆盖重发）
    stringRedisTemplate.opsForValue().set(key, code, OTP_TTL);
    return code;
  }
}
