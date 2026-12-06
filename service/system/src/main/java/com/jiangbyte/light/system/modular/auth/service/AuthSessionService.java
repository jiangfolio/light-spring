package com.jiangbyte.light.system.modular.auth.service;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.jiangbyte.light.common.crypto.Sm2PasswordCipher;
import com.jiangbyte.light.common.exception.BizException;
import com.jiangbyte.light.system.core.support.AdminSessionMetaStore;
import com.jiangbyte.light.system.core.support.AppConfigSupport;
import com.jiangbyte.light.system.core.support.AuditSupport;
import com.jiangbyte.light.system.core.support.CaptchaSupport;
import com.jiangbyte.light.system.core.support.CurrentUser;
import com.jiangbyte.light.system.core.support.OtpSupport;
import com.jiangbyte.light.system.core.support.PasswordSupport;
import com.jiangbyte.light.system.core.support.ReauthSupport;
import com.jiangbyte.light.system.core.support.SessionRegistry;
import com.jiangbyte.light.system.modular.auth.dto.AuthDtos.CaptchaResp;
import com.jiangbyte.light.system.modular.auth.dto.AuthDtos.LoginReq;
import com.jiangbyte.light.system.modular.auth.dto.AuthDtos.LoginResp;
import com.jiangbyte.light.system.modular.auth.dto.AuthDtos.LoginUser;
import com.jiangbyte.light.system.modular.auth.dto.AuthDtos.PublicKeyResp;
import com.jiangbyte.light.system.modular.auth.dto.AuthDtos.ReauthReq;
import com.jiangbyte.light.system.modular.auth.dto.AuthDtos.ReauthResp;
import com.jiangbyte.light.system.modular.user.entity.SysUser;
import com.jiangbyte.light.system.modular.user.mapper.SysUserMapper;
import java.time.LocalDateTime;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** 认证会话：验证码、账密/邮箱验证码登录、登出、公钥与二次确认。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthSessionService {

  private final SysUserMapper userMapper;
  private final Sm2PasswordCipher pwdCipher;
  private final CaptchaSupport captchaSupport;
  private final OtpSupport otpSupport;
  private final PasswordSupport passwordSupport;
  private final ReauthSupport reauthSupport;
  private final AppConfigSupport appConfig;
  private final AuditSupport auditSupport;
  private final SessionRegistry sessionRegistry;
  private final AdminSessionMetaStore sessionMetaStore;

  /** 签发图形验证码。 */
  public CaptchaResp captcha() {
    // 1. 生成验证码并落 Redis
    String[] pair = captchaSupport.issue();
    // 2. 组装响应
    CaptchaResp resp = new CaptchaResp();
    resp.setCaptchaId(pair[0]);
    resp.setCaptchaImage(pair[1]);
    return resp;
  }

  /** 登录：账密或邮箱验证码，成功签发 Sa-Token 会话。 */
  public LoginResp login(LoginReq req) {
    // 1. 区分登录方式
    String loginType =
        StrUtil.blankToDefault(req.getLoginType(), "password").trim().toLowerCase(Locale.ROOT);
    if ("password".equals(loginType)) {
      return loginByPassword(req);
    }
    if ("email_otp".equals(loginType)) {
      return loginByEmailOtp(req);
    }
    throw BizException.badRequest("不支持的登录方式");
  }

  /** 登出当前会话并写审计。 */
  public void logout() {
    // 1. 先取登录快照（登出后取不到）
    long userId = CurrentUser.userId();
    String username = CurrentUser.username();
    String token = StpUtil.getTokenValue();
    // 2. 摘除登记簿 / 旁路元数据并注销 Sa-Token
    sessionRegistry.removeByToken(SessionRegistry.REALM_ADMIN, token);
    sessionMetaStore.delete(token);
    StpUtil.logout();
    // 3. 写登出审计
    auditSupport.writeLoginLog(userId, username, "logout", "退出登录");
  }

  /** 输出国密公钥（前端用于 SM2 加密密码）。 */
  public PublicKeyResp publicKey() {
    PublicKeyResp resp = new PublicKeyResp();
    resp.setPublicKey(pwdCipher.publicKeyHex());
    return resp;
  }

  /** 敏感操作二次确认：校验当前密码并签发一次性票据。 */
  public ReauthResp reauth(ReauthReq req) {
    // 1. 解密并校验当前密码
    String plain = pwdCipher.decryptPassword(req.getPassword());
    long userId = CurrentUser.userId();
    SysUser user = userMapper.selectById(userId);
    if (user == null) {
      throw BizException.unauthorized("用户不存在");
    }
    if (!passwordSupport.matches(user.getPasswordHash(), plain)) {
      throw BizException.badRequest("密码不正确");
    }
    // 2. 签发一次性票据
    ReauthResp resp = new ReauthResp();
    resp.setReauthTicket(reauthSupport.issue(userId));
    return resp;
  }

  /** 账密登录。 */
  private LoginResp loginByPassword(LoginReq req) {
    // 1. 校验图形验证码
    if (!captchaSupport.verify(req.getCaptchaId(), req.getCaptchaCode())) {
      auditSupport.writeLoginLog(0, StrUtil.blankToDefault(req.getUsername(), ""), "fail", "验证码错误");
      throw BizException.badRequest("验证码错误");
    }
    // 2. 解密 SM2 密文（兼容本地演示明文）
    String plain = pwdCipher.decryptPassword(req.getPassword());
    // 3. 查用户；不存在统一失败，防枚举
    SysUser user = findByUsername(req.getUsername());
    if (user == null) {
      auditSupport.writeLoginLog(
          0, StrUtil.blankToDefault(req.getUsername(), ""), "fail", "用户名或密码错误");
      throw BizException.unauthorized("用户名或密码错误");
    }
    // 4. 状态与锁定检查
    assertActive(user, "用户名或密码错误");
    // 5. 校验密码；失败累加并可能锁定
    if (!passwordSupport.matches(user.getPasswordHash(), plain)) {
      boolean locked = onAuthFail(user);
      auditSupport.writeLoginLog(
          user.getId(),
          user.getUsername(),
          locked ? "locked" : "fail",
          locked ? "连续登录失败，账号已锁定" : "用户名或密码错误");
      throw BizException.unauthorized("用户名或密码错误");
    }
    // 6. 签发会话
    return issueSession(user, "账密登录成功");
  }

  /** 邮箱验证码登录。 */
  private LoginResp loginByEmailOtp(LoginReq req) {
    // 1. 校验图形验证码与邮箱格式
    if (!captchaSupport.verify(req.getCaptchaId(), req.getCaptchaCode())) {
      auditSupport.writeLoginLog(0, StrUtil.blankToDefault(req.getEmail(), ""), "fail", "验证码错误");
      throw BizException.badRequest("验证码错误");
    }
    String email = OtpSupport.normalizeEmail(req.getEmail());
    if (!OtpSupport.validEmail(email)) {
      throw BizException.badRequest("邮箱格式不正确");
    }
    if (StrUtil.isBlank(req.getOtpCode())) {
      throw BizException.badRequest("请输入验证码");
    }
    // 2. 按邮箱查用户；不存在统一失败，防枚举
    SysUser user =
        userMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getEmail, email));
    if (user == null) {
      auditSupport.writeLoginLog(0, email, "fail", "邮箱或验证码错误");
      throw BizException.unauthorized("邮箱或验证码错误");
    }
    // 3. 状态与锁定检查
    assertActive(user, "邮箱或验证码错误");
    // 4. 校验 OTP；失败同样累加
    if (!otpSupport.verify(OtpSupport.SCENE_LOGIN, email, req.getOtpCode())) {
      boolean locked = onAuthFail(user);
      auditSupport.writeLoginLog(
          user.getId(),
          user.getUsername(),
          locked ? "locked" : "fail",
          locked ? "连续登录失败，账号已锁定" : "邮箱或验证码错误");
      throw BizException.unauthorized("邮箱或验证码错误");
    }
    // 5. 签发会话
    return issueSession(user, "邮箱验证码登录成功");
  }

  /** 签发会话：清锁、登录、登记、审计。 */
  private LoginResp issueSession(SysUser user, String message) {
    // 1. 判定是否强制改密（标记位或密码过期）
    boolean mustChange =
        (user.getMustChangePassword() != null && user.getMustChangePassword() == 1)
            || passwordExpired(user);
    LambdaUpdateWrapper<SysUser> clear =
        new LambdaUpdateWrapper<SysUser>()
            .eq(SysUser::getId, user.getId())
            .set(SysUser::getFailCount, 0)
            .set(SysUser::getLockedUntil, null)
            .set(SysUser::getMustChangePassword, mustChange ? 1 : 0)
            .set(SysUser::getUpdatedBy, user.getId());
    userMapper.update(null, clear);
    // 2. Sa-Token 登录并写入 token 会话快照（供操作审计免回查 DB）
    StpUtil.login(user.getId());
    String token = StpUtil.getTokenValue();
    SaSession tokenSession = StpUtil.getTokenSession();
    tokenSession.set("username", user.getUsername());
    tokenSession.set("nickname", user.getNickname());
    tokenSession.set("orgId", user.getOrgId());
    // 3. 登记在线会话（会话管理页可见）+ gozero 兼容旁路元数据（空闲超时）
    long loginAt = System.currentTimeMillis() / 1000;
    sessionRegistry.add(
        SessionRegistry.REALM_ADMIN,
        user.getId(),
        user.getUsername(),
        user.getNickname(),
        CurrentUser.clientIp(),
        CurrentUser.userAgent(),
        token,
        loginAt);
    long ttl = Math.max(SaManager.getConfig().getTimeout(), 60L);
    sessionMetaStore.put(
        token,
        user.getId(),
        user.getUsername(),
        user.getNickname(),
        String.valueOf(user.getOrgId()),
        CurrentUser.clientIp(),
        CurrentUser.userAgent(),
        loginAt,
        ttl);
    // 4. 并发会话上限：踢掉最旧会话（配置 auth.max_concurrent_sessions，0=不限）
    int maxConcurrent = appConfig.getInt("auth.max_concurrent_sessions", 0);
    if (maxConcurrent > 0) {
      for (var kicked :
          sessionRegistry.enforceMaxSessions(
              SessionRegistry.REALM_ADMIN, user.getId(), maxConcurrent, token)) {
        sessionMetaStore.delete(kicked.token());
        try {
          StpUtil.logoutByTokenValue(kicked.token());
        } catch (Exception ignored) {
          // 会话可能已过期，忽略
        }
      }
    }
    // 5. 写登录成功审计
    auditSupport.writeLoginLog(user.getId(), user.getUsername(), "success", message);
    // 6. 组装响应
    LoginResp resp = new LoginResp();
    resp.setToken(token);
    resp.setMustChangePassword(mustChange ? "1" : "0");
    LoginUser loginUser = new LoginUser();
    loginUser.setId(String.valueOf(user.getId()));
    loginUser.setUsername(user.getUsername());
    loginUser.setNickname(user.getNickname());
    loginUser.setAvatar(user.getAvatar());
    loginUser.setOrgId(String.valueOf(user.getOrgId()));
    loginUser.setEmail(user.getEmail() == null ? "" : user.getEmail());
    resp.setUser(loginUser);
    return resp;
  }

  /** 密码是否过期（expire_days=0 表示不过期）。 */
  private boolean passwordExpired(SysUser user) {
    int expireDays = appConfig.getInt("auth.password_expire_days", 90);
    if (expireDays <= 0 || user.getPasswordChangedAt() == null) {
      return false;
    }
    return user.getPasswordChangedAt().plusDays(expireDays).isBefore(LocalDateTime.now());
  }

  /** 停用/锁定统一拒绝（防枚举对外同文案）。 */
  private void assertActive(SysUser user, String rejectMessage) {
    if (user.getStatus() == null || user.getStatus() != 1) {
      auditSupport.writeLoginLog(user.getId(), user.getUsername(), "fail", "账号已停用");
      throw BizException.unauthorized(rejectMessage);
    }
    if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now())) {
      auditSupport.writeLoginLog(user.getId(), user.getUsername(), "locked", "账号已锁定");
      throw BizException.unauthorized(rejectMessage);
    }
  }

  /** 认证失败处理：原子累加失败计数，达到阈值锁定并踢下线。 */
  private boolean onAuthFail(SysUser user) {
    // 1. 读取阈值配置（非法配置回落默认值）
    int maxFail = Math.max(appConfig.getInt("auth.max_fail_attempts", 5), 1);
    int lockMinutes = Math.max(appConfig.getInt("auth.lock_minutes", 30), 1);
    // 2. 原子累加 fail_count，避免并发丢失更新
    userMapper.update(
        null,
        new LambdaUpdateWrapper<SysUser>()
            .eq(SysUser::getId, user.getId())
            .setSql("fail_count = IFNULL(fail_count, 0) + 1")
            .set(SysUser::getUpdatedBy, user.getId()));
    SysUser latest = userMapper.selectById(user.getId());
    int newCount = latest == null || latest.getFailCount() == null ? 1 : latest.getFailCount();
    boolean locked = newCount >= maxFail;
    if (locked) {
      // 3. 写锁定时间（幂等：已锁可覆盖延长）
      userMapper.update(
          null,
          new LambdaUpdateWrapper<SysUser>()
              .eq(SysUser::getId, user.getId())
              .set(SysUser::getLockedUntil, LocalDateTime.now().plusMinutes(lockMinutes))
              .set(SysUser::getUpdatedBy, user.getId()));
      // 4. 强退全部在线会话（登记簿 + 旁路元数据 + Sa-Token）
      for (var entry : sessionRegistry.clearUser(SessionRegistry.REALM_ADMIN, user.getId())) {
        sessionMetaStore.delete(entry.token());
        try {
          StpUtil.logoutByTokenValue(entry.token());
        } catch (Exception ignored) {
          // 可能已过期
        }
      }
      try {
        StpUtil.logout(user.getId());
      } catch (Exception ignored) {
        // 当前请求未登录，忽略
      }
    }
    return locked;
  }

  private SysUser findByUsername(String username) {
    if (StrUtil.isBlank(username)) {
      return null;
    }
    return userMapper.selectOne(
        new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username.trim()));
  }
}
