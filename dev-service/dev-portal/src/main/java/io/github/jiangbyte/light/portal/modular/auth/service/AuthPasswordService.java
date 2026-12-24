package io.github.jiangbyte.light.portal.modular.auth.service;

import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import io.github.jiangbyte.light.common.core.SaTokenKits;
import io.github.jiangbyte.light.common.core.crypto.Sm2PasswordCipher;
import io.github.jiangbyte.light.common.core.exception.BizException;
import io.github.jiangbyte.light.common.mail.MailSender;
import io.github.jiangbyte.light.portal.core.config.PortalConfig;
import io.github.jiangbyte.light.portal.modular.auth.param.ChangePasswordParam;
import io.github.jiangbyte.light.portal.modular.auth.param.ForgotResetParam;
import io.github.jiangbyte.light.portal.modular.auth.param.ForgotSendCodeParam;
import io.github.jiangbyte.light.portal.modular.auth.model.CaptchaVerifier;
import io.github.jiangbyte.light.portal.modular.biz.user.entity.BizPasswordHistory;
import io.github.jiangbyte.light.portal.modular.biz.user.entity.BizUser;
import io.github.jiangbyte.light.portal.modular.biz.user.mapper.BizPasswordHistoryMapper;
import io.github.jiangbyte.light.portal.modular.biz.user.mapper.BizUserMapper;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 门户密码：修改（需登录）、忘记密码发链接（公开）、凭一次性令牌重置（公开）。重置链接经 MailSender 投递。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthPasswordService {

    /**
     * 忘记密码重置令牌 Redis 键前缀
     */
    private static final String FORGOT_TOKEN_KEY_PREFIX = "app:portal:forgot:token:";

    /**
     * 重置令牌 -> 用户 的指针（用于重发时作废旧链接）
     */
    private static final String FORGOT_BY_USER_KEY_PREFIX = "app:portal:forgot:token_by_user:";

    /**
     * 发码间隔限流键前缀
     */
    private static final String FORGOT_INTERVAL_KEY_PREFIX = "app:portal:forgot:interval:";

    /**
     * 同一邮箱发送间隔
     */
    private static final Duration SEND_INTERVAL = Duration.ofSeconds(60);

    /**
     * 密码历史复用条数配置键
     */
    private static final String KEY_HISTORY_COUNT = "auth.password_history_count";

    /**
     * 密码历史复用条数默认值
     */
    private static final int DEFAULT_HISTORY_COUNT = 5;

    /**
     * 密码历史复用条数上限（防配置异常拖垮校验）
     */
    private static final int MAX_HISTORY_COUNT = 10;

    private final BizUserMapper bizUserMapper;
    private final BizPasswordHistoryMapper bizPasswordHistoryMapper;
    private final Sm2PasswordCipher sm2PasswordCipher;
    private final PasswordPolicyService passwordPolicyService;
    private final CaptchaVerifier captchaVerifier;
    private final StringRedisTemplate stringRedisTemplate;
    private final io.github.jiangbyte.light.portal.modular.config.model.SysConfigReader
            sysConfigReader;
    private final PortalConfig.AppProperties appProperties;
    private final MailSender mailSender;

    /**
     * 修改密码：校验原密码 + 新密码策略 + 历史不复用，成功后全端强退。
     */
    @Transactional(rollbackFor = Exception.class)
    public void change(ChangePasswordParam req) {
        // 1. 解密新旧密码（SM2）
        String oldPlain = sm2PasswordCipher.decryptPassword(req.getOldPassword());
        String newPlain = sm2PasswordCipher.decryptPassword(req.getNewPassword());
        // 2. 当前用户必须存在
        long userId = SaTokenKits.PORTAL.getLoginIdAsLong();
        BizUser user = bizUserMapper.selectById(userId);
        if (user == null) {
            throw BizException.unauthorized("未登录或登录已失效");
        }
        // 3. 校验原密码
        if (!BCrypt.checkpw(oldPlain, user.getPasswordHash())) {
            throw BizException.badRequest("原密码错误");
        }
        // 4. 新密码策略校验，且不能与原密码相同
        passwordPolicyService.validate(newPlain);
        if (BCrypt.checkpw(newPlain, user.getPasswordHash())) {
            throw BizException.badRequest("新密码不能与原密码相同");
        }
        // 5. 新密码不能与近期历史密码重复
        rejectReusedPassword(userId, newPlain);
        // 6. 条件更新密码与安全字段（清失败计数 / 锁定 / 强制改密标记）
        applyNewPassword(userId, user.getPasswordHash(), BCrypt.hashpw(newPlain));
        // 7. 改密后全端强退（前端引导重新登录）
        SaTokenKits.PORTAL.logout(userId);
        log.info("门户用户修改密码成功, user_id={}", userId);
    }

    /**
     * 忘记密码-发送重置链接（公开；未绑定邮箱静默成功，避免账号枚举）。
     */
    public void forgotSendCode(ForgotSendCodeParam req) {
        // 1. 图形验证码必校验（一次性，防刷）
        captchaVerifier.require(req.getCaptchaId(), req.getCaptchaCode());
        // 2. 邮箱格式校验（小写归一）
        String email = StrUtil.trimToEmpty(req.getEmail()).toLowerCase(java.util.Locale.ROOT);
        if (StrUtil.isBlank(email) || !Validator.isEmail(email)) {
            throw BizException.badRequest("邮箱格式不正确");
        }
        // 3. 同一邮箱发送间隔限流
        Boolean first =
                stringRedisTemplate
                        .opsForValue()
                        .setIfAbsent(FORGOT_INTERVAL_KEY_PREFIX + email, "1", SEND_INTERVAL);
        if (first == null || !first) {
            throw BizException.of(429, "发送过于频繁，请稍后再试");
        }
        // 4. 未绑定/停用账号静默返回（不暴露邮箱是否注册）
        BizUser user =
                bizUserMapper.selectOne(new LambdaQueryWrapper<BizUser>().eq(BizUser::getEmail, email));
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            return;
        }
        // 5. 生成一次性重置令牌（有效期取 otp.email_ttl_seconds，默认 300s），作废该用户旧链接
        long ttlSec =
                Math.min(Math.max(sysConfigReader.intValue("otp.email_ttl_seconds", 300), 60), 1800);
        Duration ttl = Duration.ofSeconds(ttlSec);
        String token = IdUtil.fastSimpleUUID();
        String old = stringRedisTemplate.opsForValue().get(FORGOT_BY_USER_KEY_PREFIX + user.getId());
        if (StrUtil.isNotBlank(old)) {
            stringRedisTemplate.delete(FORGOT_TOKEN_KEY_PREFIX + old);
        }
        stringRedisTemplate
                .opsForValue()
                .set(FORGOT_TOKEN_KEY_PREFIX + token, String.valueOf(user.getId()), ttl);
        stringRedisTemplate.opsForValue().set(FORGOT_BY_USER_KEY_PREFIX + user.getId(), token, ttl);
        String resetUrl =
                StrUtil.removeSuffix(appProperties.getFrontendBaseUrl(), "/")
                        + "/forgot-password?token="
                        + token;
        mailSender.sendResetLink(email, resetUrl);
    }

    /**
     * 忘记密码-凭令牌重置：一次性消费令牌，校验策略与历史后落库并全端强退。
     */
    @Transactional(rollbackFor = Exception.class)
    public void forgotReset(ForgotResetParam req) {
        // 1. 令牌必填并一次性消费
        String token = StrUtil.trimToEmpty(req.getToken());
        if (StrUtil.isBlank(token)) {
            throw BizException.badRequest("重置链接无效或已过期");
        }
        String tokenKey = FORGOT_TOKEN_KEY_PREFIX + token;
        String userIdRaw = stringRedisTemplate.opsForValue().get(tokenKey);
        stringRedisTemplate.delete(tokenKey);
        if (StrUtil.isBlank(userIdRaw)) {
            throw BizException.badRequest("重置链接无效或已过期");
        }
        // 2. 删除目标指针（若仍指向本令牌）
        long userId = Long.parseLong(userIdRaw);
        String ptr = stringRedisTemplate.opsForValue().get(FORGOT_BY_USER_KEY_PREFIX + userId);
        if (token.equals(ptr)) {
            stringRedisTemplate.delete(FORGOT_BY_USER_KEY_PREFIX + userId);
        }
        // 3. 用户必须仍存在且启用
        BizUser user = bizUserMapper.selectById(userId);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            throw BizException.badRequest("重置链接无效或已过期");
        }
        // 3. 新密码策略校验 + 历史不复用
        String newPlain = sm2PasswordCipher.decryptPassword(req.getNewPassword());
        passwordPolicyService.validate(newPlain);
        rejectReusedPassword(userId, newPlain);
        // 4. 落库新密码并全端强退
        applyNewPassword(userId, user.getPasswordHash(), BCrypt.hashpw(newPlain));
        SaTokenKits.PORTAL.logout(userId);
        log.info("门户用户重置密码成功, user_id={}", userId);
    }

    /**
     * 校验新密码不与近期历史密码重复。
     */
    private void rejectReusedPassword(long userId, String newPlain) {
        // 1. 读取复用条数配置（默认 5，上限 10）
        int count = readHistoryCount();
        // 2. 拉取最近 N 条历史哈希，逐一比对命中即拒绝
        List<BizPasswordHistory> rows =
                bizPasswordHistoryMapper
                        .selectPage(
                                new Page<>(1, count, false),
                                new LambdaQueryWrapper<BizPasswordHistory>()
                                        .eq(BizPasswordHistory::getUserId, userId)
                                        .orderByDesc(BizPasswordHistory::getCreatedAt)
                                        .orderByDesc(BizPasswordHistory::getId))
                        .getRecords();
        for (BizPasswordHistory row : rows) {
            if (BCrypt.checkpw(newPlain, row.getPasswordHash())) {
                throw BizException.badRequest("新密码不能与最近使用过的密码相同");
            }
        }
    }

    /**
     * 读取历史复用条数配置并夹取到合法区间。
     */
    private int readHistoryCount() {
        // 1. 读取 auth.password_history_count（缺省 5）
        int count = sysConfigReader.intValue(KEY_HISTORY_COUNT, DEFAULT_HISTORY_COUNT);
        // 2. 非法值回落默认并限制上限，避免配置异常拖垮校验
        if (count <= 0) {
            count = DEFAULT_HISTORY_COUNT;
        }
        return Math.min(count, MAX_HISTORY_COUNT);
    }

    /**
     * 条件更新新密码并记录被替换的旧密码历史（清空锁定与失败计数、强制改密标记）。
     */
    private void applyNewPassword(long userId, String oldHash, String newHash) {
        // 1. 读当前认证代际；主键 + 旧哈希条件更新，显式清空锁定与计数
        BizUser current = bizUserMapper.selectById(userId);
        if (current == null) {
            throw BizException.of(409, "密码已被并发修改，请重新操作");
        }
        LocalDateTime now = LocalDateTime.now();
        int rows =
                bizUserMapper.update(
                        null,
                        new LambdaUpdateWrapper<BizUser>()
                                .set(
                                        BizUser::getAuthVersion,
                                        nextAuthVersion(current.getAuthVersion()))
                                .set(BizUser::getPasswordHash, newHash)
                                .set(BizUser::getPasswordChangedAt, now)
                                .set(BizUser::getMustChangePassword, 0)
                                .set(BizUser::getFailCount, 0)
                                .set(BizUser::getLockedUntil, null)
                                .set(BizUser::getUpdatedAt, now)
                                .eq(BizUser::getId, userId)
                                .eq(BizUser::getPasswordHash, oldHash));
        if (rows == 0) {
            throw BizException.of(409, "密码已被并发修改，请重新操作");
        }
        // 2. 记录被替换的「旧」密码哈希，供后续复用校验
        if (StrUtil.isNotBlank(oldHash)) {
            BizPasswordHistory history = new BizPasswordHistory();
            history.setUserId(userId);
            history.setPasswordHash(oldHash);
            history.setCreatedAt(now);
            bizPasswordHistoryMapper.insert(history);
        }
    }

    /** 下一认证代际：当前值 +1。 */
    private static long nextAuthVersion(Long current) {
        return (current == null ? 0L : current) + 1L;
    }
}
