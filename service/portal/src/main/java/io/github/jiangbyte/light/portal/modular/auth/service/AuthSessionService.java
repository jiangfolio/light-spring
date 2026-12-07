package io.github.jiangbyte.light.portal.modular.auth.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import io.github.jiangbyte.light.common.crypto.Sm2PasswordCipher;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.portal.modular.auth.convert.AuthUserConvert;
import io.github.jiangbyte.light.portal.modular.auth.dto.CaptchaResp;
import io.github.jiangbyte.light.portal.modular.auth.dto.LoginReq;
import io.github.jiangbyte.light.portal.modular.auth.dto.LoginResp;
import io.github.jiangbyte.light.portal.modular.auth.dto.PublicKeyResp;
import io.github.jiangbyte.light.portal.modular.auth.dto.ReauthReq;
import io.github.jiangbyte.light.portal.modular.auth.dto.ReauthResp;
import io.github.jiangbyte.light.portal.modular.auth.dto.RegisterReq;
import io.github.jiangbyte.light.portal.modular.auth.model.CaptchaVerifier;
import io.github.jiangbyte.light.portal.modular.biz.user.entity.BizUser;
import io.github.jiangbyte.light.portal.modular.biz.user.mapper.BizUserMapper;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/** 门户认证会话：验证码、账密 / 邮箱验证码登录、自助注册、登出、公钥、二次确认。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthSessionService {

  /** 用户名规则：3~32 位字母数字下划线（与前端 validateUsername 一致） */
  private static final Pattern USERNAME_RE = Pattern.compile("^[a-zA-Z0-9_]{3,32}$");

  /** 昵称长度上限（表字段 VARCHAR(64)） */
  private static final int NICKNAME_MAX = 64;

  /** 连续失败锁定阈值 */
  private static final int MAX_FAIL_ATTEMPTS = 5;

  /** 锁定时长（分钟） */
  private static final int LOCK_MINUTES = 30;

  /** 验证码有效期 */
  private static final Duration CAPTCHA_TTL = Duration.ofMinutes(5);

  /** 二次确认票据有效期 */
  private static final Duration REAUTH_TTL = Duration.ofMinutes(5);

  /** 二次确认票据 Redis 键前缀 */
  private static final String REAUTH_KEY_PREFIX = "portal:reauth:";

  /** 账密登录方式标识 */
  private static final String LOGIN_PASSWORD = "password";

  /** 邮箱验证码登录方式标识 */
  private static final String LOGIN_EMAIL_OTP = "email_otp";

  /** 邮箱登录验证码 Redis 键前缀（与 AuthEmailService 共用约定） */
  private static final String OTP_LOGIN_KEY_PREFIX = "portal:otp:login:";

  private final BizUserMapper bizUserMapper;
  private final Sm2PasswordCipher sm2PasswordCipher;
  private final StringRedisTemplate stringRedisTemplate;
  private final CaptchaVerifier captchaVerifier;
  private final PasswordPolicyService passwordPolicyService;
  private final AuthUserConvert authUserConvert;

  /** 生成图形验证码。 */
  public CaptchaResp captcha() {
    // 1. 生成 4 位图形验证码图
    LineCaptcha captcha = CaptchaUtil.createLineCaptcha(120, 40, 4, 20);
    String id = IdUtil.fastSimpleUUID();
    // 2. 写入 Redis（portal 命名空间，5 分钟有效）
    stringRedisTemplate
        .opsForValue()
        .set(CaptchaVerifier.CAPTCHA_KEY_PREFIX + id, captcha.getCode(), CAPTCHA_TTL);
    // 3. 组装响应（data URI 形态，前端可直接作为图片源）
    CaptchaResp resp = new CaptchaResp();
    resp.setCaptchaId(id);
    resp.setCaptchaImage("data:image/png;base64," + captcha.getImageBase64());
    return resp;
  }

  /** 返回 SM2 公钥。 */
  public PublicKeyResp publicKey() {
    PublicKeyResp resp = new PublicKeyResp();
    resp.setPublicKey(sm2PasswordCipher.publicKeyHex());
    return resp;
  }

  /** 自助注册：验证码 + 用户名 / 密码策略校验后创建门户用户。 */
  public void register(RegisterReq req) {
    // 1. 图形验证码必校验（一次性，防机器注册）
    captchaVerifier.require(req.getCaptchaId(), req.getCaptchaCode());
    // 2. 用户名规则：3~32 位字母数字下划线
    String username = StrUtil.trimToEmpty(req.getUsername());
    if (!USERNAME_RE.matcher(username).matches()) {
      throw BizException.badRequest("用户名须为 3~32 位字母、数字或下划线");
    }
    // 3. 密码策略校验（SM2 解密后按公开策略执行）
    String plain = sm2PasswordCipher.decryptPassword(req.getPassword());
    passwordPolicyService.validate(plain);
    // 4. 昵称可选：缺省回落用户名，长度超限直接拒绝
    String nickname = StrUtil.trimToEmpty(req.getNickname());
    if (nickname.length() > NICKNAME_MAX) {
      throw BizException.badRequest("昵称长度不能超过 " + NICKNAME_MAX + " 个字符");
    }
    if (StrUtil.isBlank(nickname)) {
      nickname = username;
    }
    // 5. 邮箱可选：格式与占用校验（绑定邮箱唯一）
    String email = StrUtil.trimToEmpty(req.getEmail());
    if (StrUtil.isNotBlank(email)) {
      requireEmailFormat(email);
      rejectEmailOccupied(email, null);
    }
    // 6. 用户名占用前置校验（唯一键兜底并发）
    BizUser existing =
        bizUserMapper.selectOne(
            new LambdaQueryWrapper<BizUser>().eq(BizUser::getUsername, username));
    if (existing != null) {
      throw BizException.badRequest("用户名已存在");
    }
    // 7. 落库：BCrypt 哈希、启用状态、不强制改密
    LocalDateTime now = LocalDateTime.now();
    BizUser user = new BizUser();
    user.setUsername(username);
    user.setPasswordHash(BCrypt.hashpw(plain));
    user.setNickname(nickname);
    user.setAvatar("");
    user.setEmail(StrUtil.blankToDefault(email, null));
    user.setStatus(1);
    user.setFailCount(0);
    user.setMustChangePassword(0);
    user.setPasswordChangedAt(now);
    user.setCreatedBy(0L);
    user.setUpdatedBy(0L);
    user.setCreatedAt(now);
    user.setUpdatedAt(now);
    try {
      bizUserMapper.insert(user);
    } catch (DuplicateKeyException ex) {
      // 8. 并发注册同名 / 同邮箱命中唯一键，收敛为业务错误
      throw BizException.badRequest("用户名或邮箱已被占用");
    }
    log.info("门户用户注册成功, userId={}, username={}", user.getId(), username);
  }

  /** 登录：按 login_type 分发账密 / 邮箱验证码两种方式。 */
  public LoginResp login(LoginReq req) {
    // 1. 缺省按账密登录，按类型 switch 分发
    String loginType =
        StrUtil.blankToDefault(StrUtil.trimToEmpty(req.getLoginType()), LOGIN_PASSWORD);
    return switch (loginType) {
      case LOGIN_PASSWORD -> loginByPassword(req);
      case LOGIN_EMAIL_OTP -> loginByEmailOtp(req);
      default -> throw BizException.badRequest("不支持的登录方式");
    };
  }

  /** 账密登录：失败计数 + 锁定保护，成功发放 token。 */
  private LoginResp loginByPassword(LoginReq req) {
    // 1. 图形验证码：携带即校验（一次性）
    captchaVerifier.checkIfPresent(req.getCaptchaId(), req.getCaptchaCode());
    // 2. 用户名必填并查用户
    if (StrUtil.isBlank(req.getUsername())) {
      throw BizException.badRequest("用户名不能为空");
    }
    BizUser user =
        bizUserMapper.selectOne(
            new LambdaQueryWrapper<BizUser>().eq(BizUser::getUsername, req.getUsername().trim()));
    if (user == null) {
      throw BizException.unauthorized("用户名或密码错误");
    }
    // 3. 状态与锁定检查
    requireUsable(user);
    // 4. 解密并校验密码；失败计数，累计 5 次锁定 30 分钟
    String plain = sm2PasswordCipher.decryptPassword(req.getPassword());
    if (!BCrypt.checkpw(plain, user.getPasswordHash())) {
      recordLoginFailure(user);
      throw BizException.unauthorized("用户名或密码错误");
    }
    // 5. 成功：清失败计数并发放 token
    clearLoginFailure(user);
    return buildLoginResp(user);
  }

  /** 邮箱验证码登录：一次性消费 OTP，不存在邮箱与错误验证码返回同文案（防枚举）。 */
  private LoginResp loginByEmailOtp(LoginReq req) {
    // 1. 邮箱与验证码必填
    String email = StrUtil.trimToEmpty(req.getEmail());
    if (StrUtil.isBlank(email) || StrUtil.isBlank(req.getOtpCode())) {
      throw BizException.badRequest("邮箱与验证码不能为空");
    }
    // 2. 一次性消费验证码
    String otpKey = OTP_LOGIN_KEY_PREFIX + email;
    String cached = stringRedisTemplate.opsForValue().get(otpKey);
    stringRedisTemplate.delete(otpKey);
    if (cached == null || !cached.equals(req.getOtpCode().trim())) {
      throw BizException.unauthorized("邮箱验证码错误或已过期");
    }
    // 3. 按邮箱查用户：不存在按验证码错误同文案处理，避免邮箱枚举
    BizUser user =
        bizUserMapper.selectOne(new LambdaQueryWrapper<BizUser>().eq(BizUser::getEmail, email));
    if (user == null) {
      throw BizException.unauthorized("邮箱验证码错误或已过期");
    }
    // 4. 状态与锁定检查
    requireUsable(user);
    // 5. 发放 token
    return buildLoginResp(user);
  }

  /** 登出。 */
  public void logout() {
    // 1. 已登录才注销（登出幂等）
    if (StpUtil.isLogin()) {
      StpUtil.logout();
    }
  }

  /** 敏感操作二次确认：校验密码后签发 5 分钟短期 ticket。 */
  public ReauthResp reauth(ReauthReq req) {
    // 1. 必须已登录且用户仍存在
    long userId = StpUtil.getLoginIdAsLong();
    BizUser user = bizUserMapper.selectById(userId);
    if (user == null) {
      throw BizException.unauthorized("未登录或登录已失效");
    }
    // 2. 校验密码
    String plain = sm2PasswordCipher.decryptPassword(req.getPassword());
    if (!BCrypt.checkpw(plain, user.getPasswordHash())) {
      throw BizException.forbidden("密码错误");
    }
    // 3. 签发短期 ticket（portal 命名空间）
    String ticket = IdUtil.fastSimpleUUID();
    stringRedisTemplate
        .opsForValue()
        .set(REAUTH_KEY_PREFIX + ticket, String.valueOf(userId), REAUTH_TTL);
    ReauthResp resp = new ReauthResp();
    resp.setReauthTicket(ticket);
    return resp;
  }

  /** 校验账号可用：停用或锁定中直接拒绝。 */
  private void requireUsable(BizUser user) {
    // 1. 停用拒绝
    if (user.getStatus() != null && user.getStatus() == 0) {
      throw BizException.forbidden("账号已停用");
    }
    // 2. 锁定期内拒绝
    if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now())) {
      throw BizException.forbidden("账号已锁定");
    }
  }

  /**
   * 登录失败计数：单条原子 SQL 累加 fail_count，达阈同步写 locked_until（对齐 gozero IncrFailCount）。
   */
  private void recordLoginFailure(BizUser user) {
    // 1. 计算锁定截止时间（仅当本次累加后达阈时由 SQL IF 写入）
    LocalDateTime lockUntil = LocalDateTime.now().plusMinutes(LOCK_MINUTES);
    // 2. 单语句原子更新：MySQL SET 左到右赋值，IF 比较的是 +1 后的 fail_count，避免先读后写丢更新
    bizUserMapper.update(
        null,
        new LambdaUpdateWrapper<BizUser>()
            .eq(BizUser::getId, user.getId())
            .setSql(
                "fail_count = IFNULL(fail_count, 0) + 1, locked_until = IF(fail_count >= {0}, {1},"
                    + " locked_until)",
                MAX_FAIL_ATTEMPTS,
                lockUntil)
            .set(BizUser::getUpdatedAt, LocalDateTime.now()));
    // 3. 回读失败次数写日志（不影响锁定裁决，裁决已由 SQL 完成）
    BizUser latest = bizUserMapper.selectById(user.getId());
    int fail = latest == null || latest.getFailCount() == null ? 1 : latest.getFailCount();
    log.info("门户登录失败, userId={}, failCount={}", user.getId(), fail);
  }

  /** 登录成功：原子清零失败计数与锁定截止时间。 */
  private void clearLoginFailure(BizUser user) {
    // 1. 条件更新清锁，禁止无保护覆盖写其它字段
    bizUserMapper.update(
        null,
        new LambdaUpdateWrapper<BizUser>()
            .eq(BizUser::getId, user.getId())
            .set(BizUser::getFailCount, 0)
            .set(BizUser::getLockedUntil, null)
            .set(BizUser::getUpdatedAt, LocalDateTime.now()));
  }

  /** 组装登录成功响应（发放 token 与用户信息）。 */
  private LoginResp buildLoginResp(BizUser user) {
    // 1. 发放会话 token
    StpUtil.login(user.getId());
    // 2. 强制改密标记按 "1"/"0" 输出（与门户前端约定一致）
    LoginResp resp = new LoginResp();
    resp.setToken(StpUtil.getTokenValue());
    resp.setMustChangePassword(
        user.getMustChangePassword() != null && user.getMustChangePassword() == 1 ? "1" : "0");
    resp.setUser(authUserConvert.toLoginUser(user));
    return resp;
  }

  /** 校验邮箱格式。 */
  private void requireEmailFormat(String email) {
    if (!Validator.isEmail(email)) {
      throw BizException.badRequest("邮箱格式不正确");
    }
  }

  /** 校验邮箱未被其它账号占用；excludeUserId 用于换绑时排除自己。 */
  private void rejectEmailOccupied(String email, Long excludeUserId) {
    BizUser existing =
        bizUserMapper.selectOne(new LambdaQueryWrapper<BizUser>().eq(BizUser::getEmail, email));
    if (existing != null && (excludeUserId == null || !existing.getId().equals(excludeUserId))) {
      throw BizException.badRequest("邮箱已被其他账号绑定");
    }
  }
}
