package io.github.jiangbyte.light.system.modular.auth.service;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.session.SaSession;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.auth.SaTokenKits;
import io.github.jiangbyte.light.common.crypto.Sm2PasswordCipher;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.system.core.support.AdminSessionMetaStore;
import io.github.jiangbyte.light.system.core.support.AppConfigSupport;
import io.github.jiangbyte.light.system.core.support.AuditSupport;
import io.github.jiangbyte.light.system.core.support.CaptchaSupport;
import io.github.jiangbyte.light.system.core.support.OtpSupport;
import io.github.jiangbyte.light.system.core.support.PasswordSupport;
import io.github.jiangbyte.light.system.core.support.RbacCache;
import io.github.jiangbyte.light.system.core.support.ReauthSupport;
import io.github.jiangbyte.light.system.core.support.SessionRegistry;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.modular.auth.result.CaptchaResult;
import io.github.jiangbyte.light.system.modular.auth.param.LoginParam;
import io.github.jiangbyte.light.system.modular.auth.result.LoginResult;
import io.github.jiangbyte.light.system.modular.auth.result.LoginUserResult;
import io.github.jiangbyte.light.system.modular.auth.result.PublicKeyResult;
import io.github.jiangbyte.light.system.modular.auth.param.ReauthParam;
import io.github.jiangbyte.light.system.modular.auth.result.ReauthResult;
import io.github.jiangbyte.light.system.modular.user.entity.SysUser;
import io.github.jiangbyte.light.system.modular.user.mapper.SysUserMapper;

import java.time.LocalDateTime;
import java.util.Locale;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 认证会话：验证码、账密/邮箱验证码登录、登出、公钥与二次确认。
 */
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
    private final RbacCache rbacCache;

    /**
     * 签发图形验证码。
     */
    public CaptchaResult captcha() {
        // 1. 生成验证码并落 Redis
        CaptchaSupport.IssuedCaptcha issued = captchaSupport.issue();
        // 2. 组装响应
        CaptchaResult resp = new CaptchaResult();
        resp.setCaptchaId(issued.captchaId());
        resp.setCaptchaImage(issued.captchaImage());
        return resp;
    }

    /**
     * 登录：账密或邮箱验证码，成功签发 Sa-Token 会话。
     */
    public LoginResult login(LoginParam req) {
        // 1. 按 login_type 分发；缺省账密
        String loginType =
                StrUtil.blankToDefault(req.getLoginType(), "password").trim().toLowerCase(Locale.ROOT);
        return switch (loginType) {
            case "password" -> loginByPassword(req);
            case "email_otp" -> loginByEmailOtp(req);
            default -> throw BizException.badRequest("不支持的登录方式");
        };
    }

    /**
     * 登出当前会话并写审计。
     */
    public void logout() {
        // 1. 先取登录快照（登出后取不到）
        long userId = CurrentUser.userId();
        String username = CurrentUser.username();
        String token = SaTokenKits.SYSTEM.getTokenValue();
        // 2. 摘除登记簿 / 旁路元数据并注销 Sa-Token
        sessionRegistry.removeByToken(SessionRegistry.REALM_ADMIN, token);
        sessionMetaStore.delete(token);
        SaTokenKits.SYSTEM.logout();
        // 3. 写登出审计并失效 RBAC 缓存（对齐 gozero 登出 InvalidateUser）
        auditSupport.writeLoginLog(userId, username, "logout", "退出登录");
        rbacCache.invalidate(userId);
    }

    /**
     * 输出国密公钥（前端用于 SM2 加密密码）。
     */
    public PublicKeyResult publicKey() {
        PublicKeyResult resp = new PublicKeyResult();
        resp.setPublicKey(pwdCipher.publicKeyHex());
        return resp;
    }

    /**
     * 敏感操作二次确认：校验当前密码并签发一次性票据。
     */
    public ReauthResult reauth(ReauthParam req) {
        // 1. 解密并校验当前密码
        String plain = pwdCipher.decryptPassword(req.getPassword());
        long userId = CurrentUser.userId();
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw BizException.of(404, "用户不存在");
        }
        if (!passwordSupport.matches(user.getPasswordHash(), plain)) {
            throw BizException.badRequest("密码不正确");
        }
        // 2. 签发一次性票据
        ReauthResult resp = new ReauthResult();
        resp.setReauthTicket(reauthSupport.issue(userId));
        return resp;
    }

    /**
     * 账密登录。
     */
    private LoginResult loginByPassword(LoginParam req) {
        // 1. 校验图形验证码
        if (!captchaSupport.verify(req.getCaptchaId(), req.getCaptchaCode())) {
            auditSupport.writeLoginLog(0, StrUtil.blankToDefault(req.getUsername(), ""), "fail", "验证码错误");
            throw BizException.badRequest("验证码错误");
        }
        // 2. 解密 SM2 密文（兼容本地演示明文）；解密失败记登录审计（对齐 gozero 密码密文无效）
        String plain;
        try {
            plain = pwdCipher.decryptPassword(req.getPassword());
        } catch (Exception ex) {
            auditSupport.writeLoginLog(
                    0, StrUtil.blankToDefault(req.getUsername(), ""), "fail", "密码密文无效");
            throw BizException.badRequest("密码密文无效");
        }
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

    /**
     * 邮箱验证码登录。
     */
    private LoginResult loginByEmailOtp(LoginParam req) {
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

    /**
     * 签发会话：清锁、登录、登记、审计。
     */
    private LoginResult issueSession(SysUser user, String message) {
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
        SaTokenKits.SYSTEM.login(user.getId());
        // 2.1 登录时推进 RBAC 代际，确保权限/资源缓存为最新（对齐 gozero 登录 InvalidateUser）
        rbacCache.invalidate(user.getId());
        String token = SaTokenKits.SYSTEM.getTokenValue();
        SaSession tokenSession = SaTokenKits.SYSTEM.getTokenSession();
        tokenSession.set("username", user.getUsername());
        tokenSession.set("nickname", user.getNickname());
        tokenSession.set("orgId", user.getOrgId());
        // 会话环境快照，供中间件做 IP/UA 绑定校验（对齐 gozero session.Info.Ip/UserAgent）
        tokenSession.set("ip", CurrentUser.clientIp());
        tokenSession.set("userAgent", CurrentUser.userAgent());
        // 认证代际快照，供中间件比对吊销旧 token（对齐 gozero session.Info.AuthVersion）
        tokenSession.set("authVersion", user.getAuthVersion() == null ? 0L : user.getAuthVersion());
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
                    SaTokenKits.SYSTEM.logoutByTokenValue(kicked.token());
                } catch (Exception ex) {
                    log.debug("注销并发踢出会话失败（可能已过期）: {}", ex.getMessage());
                }
            }
        }
        // 5. 写登录成功审计
        auditSupport.writeLoginLog(user.getId(), user.getUsername(), "success", message);
        // 6. 组装响应
        LoginResult resp = new LoginResult();
        resp.setToken(token);
        resp.setMustChangePassword(mustChange ? 1 : 0);
        LoginUserResult loginUser = BeanUtil.toBean(user, LoginUserResult.class);
        loginUser.setEmail(user.getEmail() == null ? "" : user.getEmail());
        resp.setUser(loginUser);
        return resp;
    }

    /**
     * 密码是否过期（expire_days=0 表示不过期；从未改密视为已过期，对齐 gozero）。
     */
    private boolean passwordExpired(SysUser user) {
        int expireDays = appConfig.getInt("auth.password_expire_days", 90);
        if (expireDays <= 0) {
            return false;
        }
        if (user.getPasswordChangedAt() == null) {
            return true;
        }
        return user.getPasswordChangedAt().plusDays(expireDays).isBefore(LocalDateTime.now());
    }

    /**
     * 停用/锁定统一拒绝（防枚举对外同文案）。
     */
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

    /**
     * 认证失败处理：ORM 条件累加失败计数并达阈锁定，锁定后踢下线。
     */
    private boolean onAuthFail(SysUser user) {
        // 1. 读取阈值配置（非法配置回落默认值）
        int maxFail = Math.max(appConfig.getInt("auth.max_fail_attempts", 5), 1);
        int lockMinutes = Math.max(appConfig.getInt("auth.lock_minutes", 30), 1);
        LocalDateTime lockUntil = LocalDateTime.now().plusMinutes(lockMinutes);
        // 2. 有限次乐观重试：读当前 fail_count，按旧值条件回写，达阈同步写 locked_until
        boolean locked = false;
        for (int attempt = 0; attempt < 3; attempt++) {
            SysUser current = userMapper.selectById(user.getId());
            if (current == null) {
                return false;
            }
            int oldFail = current.getFailCount() == null ? 0 : current.getFailCount();
            int newFail = oldFail + 1;
            LambdaUpdateWrapper<SysUser> update =
                    new LambdaUpdateWrapper<SysUser>()
                            .eq(SysUser::getId, user.getId())
                            .set(SysUser::getFailCount, newFail)
                            .set(SysUser::getUpdatedBy, user.getId());
            if (current.getFailCount() == null) {
                update.isNull(SysUser::getFailCount);
            } else {
                update.eq(SysUser::getFailCount, current.getFailCount());
            }
            if (newFail >= maxFail) {
                update.set(SysUser::getLockedUntil, lockUntil);
            }
            if (userMapper.update(null, update) > 0) {
                locked = newFail >= maxFail;
                break;
            }
        }
        if (!locked) {
            // 重试耗尽：回读裁决是否已锁定
            SysUser latest = userMapper.selectById(user.getId());
            int count =
                    latest == null || latest.getFailCount() == null ? 0 : latest.getFailCount();
            locked = count >= maxFail;
        }
        if (locked) {
            // 3. 强退全部在线会话（登记簿 + 旁路元数据 + Sa-Token）
            for (var entry : sessionRegistry.clearUser(SessionRegistry.REALM_ADMIN, user.getId())) {
                sessionMetaStore.delete(entry.token());
                try {
                    SaTokenKits.SYSTEM.logoutByTokenValue(entry.token());
                } catch (Exception ex) {
                    log.debug("锁定后注销会话失败（可能已过期）: {}", ex.getMessage());
                }
            }
            try {
                SaTokenKits.SYSTEM.logout(user.getId());
            } catch (Exception ex) {
                log.debug("锁定后注销当前登录失败（无上下文）: {}", ex.getMessage());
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
