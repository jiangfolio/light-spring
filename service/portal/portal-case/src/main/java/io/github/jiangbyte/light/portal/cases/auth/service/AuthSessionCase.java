package io.github.jiangbyte.light.portal.cases.auth.service;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.infrastructure.auth.SaTokenKits;
import io.github.jiangbyte.light.infrastructure.security.crypto.Sm2PasswordCipher;
import io.github.jiangbyte.light.portal.api.auth.result.CaptchaResult;
import io.github.jiangbyte.light.portal.api.auth.param.LoginParam;
import io.github.jiangbyte.light.portal.api.auth.result.LoginResult;
import io.github.jiangbyte.light.portal.api.auth.result.LoginUserResult;
import io.github.jiangbyte.light.portal.api.auth.result.PublicKeyResult;
import io.github.jiangbyte.light.portal.api.auth.param.ReauthParam;
import io.github.jiangbyte.light.portal.api.auth.result.ReauthResult;
import io.github.jiangbyte.light.portal.api.auth.param.RegisterParam;
import io.github.jiangbyte.light.portal.cases.audit.service.AuditLoginLogWriter;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.portal.domain.auth.adapter.repository.IAuthRepository;
import io.github.jiangbyte.light.portal.domain.auth.model.entity.AuthUserEntity;
import io.github.jiangbyte.light.portal.domain.audit.model.entity.LoginLogEntity;
import io.github.jiangbyte.light.portal.domain.auth.model.valobj.LoginStatus;
import io.github.jiangbyte.light.portal.domain.auth.service.IAuthService;
import io.github.jiangbyte.light.portal.domain.shared.adapter.port.IAppConfigPort;
import io.github.jiangbyte.light.portal.domain.shared.adapter.port.IAuditPort;
import io.github.jiangbyte.light.portal.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.portal.domain.shared.adapter.port.IPasswordPort;
import io.github.jiangbyte.light.portal.domain.auth.adapter.port.ICaptchaVerifierPort;
import io.github.jiangbyte.light.types.exception.BizException;

import java.time.Duration;
import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * 门户认证会话：验证码、账密 / 邮箱验证码登录、自助注册、登出、公钥、二次确认。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthSessionCase implements IAuthSessionCase {

    /**
     * 二次确认票据有效期
     */
    private static final Duration REAUTH_TTL = Duration.ofMinutes(5);

    /**
     * 二次确认票据 Redis 键前缀
     */
    private static final String REAUTH_KEY_PREFIX = "portal:reauth:";

    /**
     * 账密登录方式标识
     */
    private static final String LOGIN_PASSWORD = "password";

    /**
     * 邮箱验证码登录方式标识
     */
    private static final String LOGIN_EMAIL_OTP = "email_otp";

    /**
     * 邮箱登录验证码 Redis 键前缀（与 AuthEmailCase 共用约定）
     */
    private static final String OTP_LOGIN_KEY_PREFIX = "portal:otp:login:";

    private final IAuthRepository repository;
    private final IAuthService domainService;
    private final IPasswordPort passwordPort;
    private final ICurrentUserPort currentUser;
    private final IAuditPort auditPort;
    private final IAppConfigPort appConfig;
    private final Sm2PasswordCipher sm2PasswordCipher;
    private final StringRedisTemplate stringRedisTemplate;
    private final ICaptchaVerifierPort captchaVerifier;
    private final AuditLoginLogWriter auditLoginLogWriter;

    /**
     * 生成图形验证码。
     */
    @Override
    public CaptchaResult captcha() {
        // 1. 位数与 TTL 取配置（对齐 gozero captcha.length / captcha.ttl_seconds）
        int length = Math.min(Math.max(appConfig.getInt("captcha.length", 4), 4), 8);
        long ttl = Math.min(Math.max(appConfig.getInt("captcha.ttl_seconds", 120), 30), 600);
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(120, 40, length, 20);
        String id = IdUtil.fastSimpleUUID();
        // 2. 写入 Redis（portal 命名空间）
        stringRedisTemplate
                .opsForValue()
                .set(
                        ICaptchaVerifierPort.CAPTCHA_KEY_PREFIX + id,
                        captcha.getCode(),
                        java.time.Duration.ofSeconds(ttl));
        // 3. 组装响应（data URI 形态，前端可直接作为图片源）
        CaptchaResult resp = new CaptchaResult();
        resp.setCaptchaId(id);
        // 裸 base64 返回（对齐 gozero；前端自行补 data: 前缀）
        resp.setCaptchaImage(captcha.getImageBase64());
        return resp;
    }

    /**
     * 返回 SM2 公钥。
     */
    @Override
    public PublicKeyResult publicKey() {
        PublicKeyResult resp = new PublicKeyResult();
        resp.setPublicKey(sm2PasswordCipher.publicKeyHex());
        return resp;
    }

    /**
     * 自助注册：验证码 + 用户名 / 密码策略校验后创建门户用户。
     */
    @Override
    public void register(RegisterParam req) {
        // 1. 图形验证码必校验（一次性，防机器注册）
        captchaVerifier.require(req.getCaptchaId(), req.getCaptchaCode());
        // 2. 用户名规则：3~32 位字母数字下划线
        String username = domainService.requireUsername(req.getUsername());
        // 3. 密码策略校验（SM2 解密后按公开策略执行）
        String plain = passwordPort.decrypt(req.getPassword());
        domainService.validatePolicy(plain);
        // 4. 昵称可选：缺省回落用户名，长度超限直接拒绝
        String nickname = domainService.requireNickname(req.getNickname(), username);
        // 5. 邮箱可选：格式与占用校验（绑定邮箱唯一，小写归一）
        String email = domainService.normalizeRegistrationEmail(req.getEmail());
        if (email != null) {
            domainService.rejectEmailOccupied(email, null);
        }
        // 6. 用户名占用前置校验（唯一键兜底并发）
        domainService.requireUsernameFree(username);
        // 7. 落库：密码哈希、启用状态、不强制改密
        LocalDateTime now = LocalDateTime.now();
        AuthUserEntity user = new AuthUserEntity();
        user.setUsername(username);
        user.setPasswordHash(passwordPort.hash(plain));
        user.setNickname(nickname);
        user.setAvatar("");
        user.setEmail(email);
        user.setStatus(1);
        user.setFailCount(0);
        user.setMustChangePassword(0);
        user.setPasswordChangedAt(now);
        user.setCreatedBy(0L);
        user.setUpdatedBy(0L);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        long userId;
        try {
            userId = repository.register(user);
        } catch (DuplicateKeyException ex) {
            // 8. 并发注册同名 / 同邮箱命中唯一键，收敛为业务错误
            throw BizException.badRequest("用户名或邮箱已被占用");
        }
        auditPort.setSummary("用户注册");
        log.info("门户用户注册成功, userId={}, username={}", userId, username);
    }

    /**
     * 登录：按 login_type 分发账密 / 邮箱验证码两种方式。
     */
    @Override
    public LoginResult login(LoginParam req) {
        // 1. 缺省按账密登录，按类型 switch 分发
        String loginType =
                StrUtil.blankToDefault(StrUtil.trimToEmpty(req.getLoginType()), LOGIN_PASSWORD);
        return switch (loginType) {
            case LOGIN_PASSWORD -> loginByPassword(req);
            case LOGIN_EMAIL_OTP -> loginByEmailOtp(req);
            default -> throw BizException.badRequest("不支持的登录方式");
        };
    }

    /**
     * 账密登录：失败计数 + 锁定保护，成功发放 token。
     */
    private LoginResult loginByPassword(LoginParam req) {
        String username = StrUtil.blankToDefault(req.getUsername(), "");
        // 1. 图形验证码必校验（一次性，防爆破）
        try {
            captchaVerifier.require(req.getCaptchaId(), req.getCaptchaCode());
        } catch (BizException ex) {
            writeLoginLog(0, username, "fail", "验证码错误");
            throw ex;
        }
        // 2. 用户名必填并查用户
        if (StrUtil.isBlank(req.getUsername())) {
            throw BizException.badRequest("用户名不能为空");
        }
        AuthUserEntity user = repository.findByUsername(req.getUsername()).orElse(null);
        if (user == null) {
            writeLoginLog(0, username, "fail", "用户名或密码错误");
            throw BizException.unauthorized("用户名或密码错误");
        }
        // 3. 状态与锁定检查（对外统一文案，防枚举）
        requireUsable(user, "用户名或密码错误");
        // 4. 解密并校验密码；失败计数，累计 5 次锁定 30 分钟
        String plain = passwordPort.decrypt(req.getPassword());
        if (!domainService.passwordMatches(user, plain)) {
            recordLoginFailure(user);
            writeLoginLog(user.getId(), user.getUsername(), "fail", "用户名或密码错误");
            throw BizException.unauthorized("用户名或密码错误");
        }
        // 5. 成功：清失败计数并发放 token
        clearLoginFailure(user);
        writeLoginLog(user.getId(), user.getUsername(), "success", "账密登录成功");
        return buildLoginResp(user);
    }

    /**
     * 邮箱验证码登录：一次性消费 OTP，不存在邮箱与错误验证码返回同文案（防枚举）。
     */
    private LoginResult loginByEmailOtp(LoginParam req) {
        // 1. 图形验证码必校验（与账密登录一致）
        try {
            captchaVerifier.require(req.getCaptchaId(), req.getCaptchaCode());
        } catch (BizException ex) {
            writeLoginLog(0, StrUtil.blankToDefault(req.getEmail(), ""), "fail", "验证码错误");
            throw ex;
        }
        // 2. 邮箱与验证码必填，邮箱小写归一
        String email = StrUtil.trimToEmpty(req.getEmail()).toLowerCase(java.util.Locale.ROOT);
        if (!Validator.isEmail(email)) {
            throw BizException.badRequest("邮箱格式不正确");
        }
        requireEmailChannel(req.getChannel());
        if (StrUtil.isBlank(req.getOtpCode())) {
            throw BizException.badRequest("请输入验证码");
        }
        // 3. 按邮箱查用户：不存在按验证码错误同文案处理，避免邮箱枚举
        AuthUserEntity user = repository.findByEmail(email).orElse(null);
        if (user == null) {
            writeLoginLog(0, email, "fail", "邮箱或验证码错误");
            throw BizException.unauthorized("邮箱验证码错误或已过期");
        }
        // 4. 状态与锁定检查（对外统一文案）
        requireUsable(user, "邮箱验证码错误或已过期");
        // 5. 原子校验验证码（仅匹配才删），失败累计并可能锁定
        String otpKey = OTP_LOGIN_KEY_PREFIX + email;
        boolean ok =
                io.github.jiangbyte.light.infrastructure.cache.RedisScripts.compareAndDelete(
                        stringRedisTemplate, otpKey, req.getOtpCode().trim(), true);
        if (!ok) {
            recordLoginFailure(user);
            writeLoginLog(user.getId(), user.getUsername(), "fail", "邮箱或验证码错误");
            throw BizException.unauthorized("邮箱验证码错误或已过期");
        }
        // 6. 成功：清失败计数并发放 token
        clearLoginFailure(user);
        writeLoginLog(user.getId(), user.getUsername(), "success", "邮箱验证码登录成功");
        return buildLoginResp(user);
    }

    /**
     * 通道校验：空值按 email，非 email 拒绝（对齐 gozero NormalizeChannel + 400）。
     */
    private void requireEmailChannel(String channel) {
        String ch = channel == null ? "" : channel.trim().toLowerCase(java.util.Locale.ROOT);
        if (!ch.isEmpty() && !"email".equals(ch)) {
            throw BizException.badRequest("暂不支持该发送通道");
        }
    }

    /**
     * 登出（写登录审计 logout）。
     */
    @Override
    public void logout() {
        // 1. 已登录才注销（登出幂等）
        if (SaTokenKits.PORTAL.isLogin()) {
            long userId = currentUser.userId();
            AuthUserEntity user = repository.findById(userId).orElse(null);
            String username = user == null ? "" : StrUtil.blankToDefault(user.getUsername(), "");
            SaTokenKits.PORTAL.logout();
            writeLoginLog(userId, username, "logout", "退出登录");
        }
    }

    /**
     * 敏感操作二次确认：校验密码后签发 5 分钟短期 ticket。
     */
    @Override
    public ReauthResult reauth(ReauthParam req) {
        // 1. 必须已登录且用户仍存在
        long userId = currentUser.userId();
        AuthUserEntity user =
                repository.findById(userId).orElseThrow(() -> BizException.of(404, "用户不存在"));
        // 2. 校验密码（错误码对齐 gozero：错密码 400）
        String plain = passwordPort.decrypt(req.getPassword());
        if (!domainService.passwordMatches(user, plain)) {
            throw BizException.badRequest("密码不正确");
        }
        // 3. 签发短期 ticket（portal 命名空间）
        String ticket = IdUtil.fastSimpleUUID();
        stringRedisTemplate
                .opsForValue()
                .set(REAUTH_KEY_PREFIX + ticket, String.valueOf(userId), REAUTH_TTL);
        ReauthResult resp = new ReauthResult();
        resp.setReauthTicket(ticket);
        return resp;
    }

    /**
     * 校验账号可用：状态非 1 或锁定期内直接拒绝（对外统一文案，防枚举）。
     */
    private void requireUsable(AuthUserEntity user, String rejectMessage) {
        LoginStatus status = domainService.checkLoginStatus(user);
        // 1. 仅 status==1 视为启用，其余（停用/其它异常值/null）一律拒绝
        if (status == LoginStatus.DISABLED) {
            writeLoginLog(user.getId(), user.getUsername(), "fail", "账号已停用");
            throw BizException.unauthorized(rejectMessage);
        }
        // 2. 锁定期内拒绝
        if (status == LoginStatus.LOCKED) {
            writeLoginLog(user.getId(), user.getUsername(), "locked", "账号已锁定");
            throw BizException.unauthorized(rejectMessage);
        }
    }

    /**
     * 登录失败计数：单条原子 SQL 累加 fail_count，达阈同步写 locked_until（对齐 gozero IncrFailCount）。
     */
    private void recordLoginFailure(AuthUserEntity user) {
        // 1. 计算锁定截止时间（仅当本次累加后达阈时由 SQL IF 写入）
        LocalDateTime lockUntil =
                LocalDateTime.now().plusMinutes(IAuthService.LOCK_MINUTES);
        // 2. 单语句原子更新并回读失败次数
        int fail =
                repository.incrementFailCountAndMaybeLock(
                        user.getId(), IAuthService.MAX_FAIL_ATTEMPTS, lockUntil);
        // 3. 达到阈值即强退该账号全部会话（对齐 gozero DeleteAllByUser）
        if (fail >= IAuthService.MAX_FAIL_ATTEMPTS) {
            try {
                SaTokenKits.PORTAL.logout(user.getId());
            } catch (Exception ex) {
                log.debug("门户锁定后注销会话失败（可能无上下文）: {}", ex.getMessage());
            }
        }
        log.info("门户登录失败, userId={}, failCount={}", user.getId(), fail);
    }

    /**
     * 登录成功：原子清零失败计数与锁定截止时间。
     */
    private void clearLoginFailure(AuthUserEntity user) {
        repository.clearAuthFailure(user.getId());
    }

    /**
     * 写登录审计（SM3 链式），失败不影响登录主流程。
     */
    private void writeLoginLog(long userId, String username, String result, String message) {
        try {
            LoginLogEntity row = new LoginLogEntity();
            row.setUserId(userId);
            row.setUsername(StrUtil.blankToDefault(username, ""));
            row.setIp(io.github.jiangbyte.light.infrastructure.auth.CurrentUser.clientIp());
            row.setUserAgent(
                    StrUtil.maxLength(io.github.jiangbyte.light.infrastructure.auth.CurrentUser.userAgent(), 255));
            row.setResult(result);
            row.setMessage(StrUtil.maxLength(StrUtil.blankToDefault(message, ""), 250));
            row.setCreatedAt(LocalDateTime.now());
            auditLoginLogWriter.write(row);
        } catch (Exception ex) {
            log.error("写门户登录审计失败 user={} result={}", username, result, ex);
        }
    }

    /**
     * 组装登录成功响应（发放 token 与用户信息）。
     */
    private LoginResult buildLoginResp(AuthUserEntity user) {
        // 1. 发放会话 token，并写入会话环境快照（供中间件做 IP/UA 绑定校验）
        SaTokenKits.PORTAL.login(user.getId());
        cn.dev33.satoken.session.SaSession tokenSession = SaTokenKits.PORTAL.getTokenSession();
        tokenSession.set("ip", io.github.jiangbyte.light.infrastructure.auth.CurrentUser.clientIp());
        tokenSession.set("userAgent", io.github.jiangbyte.light.infrastructure.auth.CurrentUser.userAgent());
        // 认证代际快照（改密/停用/跨服务变更后旧 token 失效）
        tokenSession.set("authVersion", domainService.authVersion(user));
        // 2. 强制改密标记按 "1"/"0" 输出（与门户前端约定一致）
        LoginResult resp = new LoginResult();
        resp.setToken(SaTokenKits.PORTAL.getTokenValue());
        resp.setMustChangePassword(domainService.mustChangePassword(user) ? 1 : 0);
        LoginUserResult loginUser = BeanUtil.toBean(user, LoginUserResult.class);
        loginUser.setEmail(user.getEmail() == null ? "" : user.getEmail());
        resp.setUser(loginUser);
        return resp;
    }
}
