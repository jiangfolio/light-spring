package io.github.jiangbyte.light.system.modular.auth.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.crypto.Sm2PasswordCipher;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.system.core.support.CaptchaSupport;
import io.github.jiangbyte.light.system.core.support.OtpSupport;
import io.github.jiangbyte.light.system.core.support.PasswordSupport;
import io.github.jiangbyte.light.system.modular.auth.dto.AuthDtos.ChangePasswordReq;
import io.github.jiangbyte.light.system.modular.auth.dto.AuthDtos.ForgotResetReq;
import io.github.jiangbyte.light.system.modular.auth.dto.AuthDtos.ForgotSendCodeReq;
import io.github.jiangbyte.light.system.modular.user.entity.SysUser;
import io.github.jiangbyte.light.system.modular.user.mapper.SysUserMapper;
import java.time.Duration;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/** 密码安全：修改密码与忘记密码重置。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthPasswordService {

  /** 找回密码重置令牌：对齐 gozero admin:otp:reset_password:email:token:。 */
  private static final String RESET_KEY_PREFIX = "admin:otp:reset_password:email:token:";

  private static final long RESET_TTL_SECONDS = 1800;

  private final SysUserMapper userMapper;
  private final Sm2PasswordCipher pwdCipher;
  private final PasswordSupport passwordSupport;
  private final CaptchaSupport captchaSupport;
  private final StringRedisTemplate redis;

  /** 管理端前端根地址（重置邮件链接） */
  @Value("${light.frontend-base-url}")
  private String frontendBaseUrl;

  /** 修改密码：校验旧密码、策略与历史，更新哈希并落历史。 */
  public void change(ChangePasswordReq req) {
    // 1. 解密并校验旧密码
    long userId = CurrentUser.userId();
    SysUser user = userMapper.selectById(userId);
    if (user == null) {
      throw BizException.unauthorized("用户不存在");
    }
    String oldPlain = pwdCipher.decryptPassword(req.getOldPassword());
    if (!passwordSupport.matches(user.getPasswordHash(), oldPlain)) {
      throw BizException.badRequest("当前密码不正确");
    }
    // 2. 校验新密码策略与历史防复用
    String newPlain = pwdCipher.decryptPassword(req.getNewPassword());
    passwordSupport.validatePolicy(newPlain);
    passwordSupport.checkSysHistoryAndSave(userId, user.getPasswordHash(), newPlain);
    // 3. 更新哈希与改密时间，清除强制改密标记
    LambdaUpdateWrapper<SysUser> update =
        new LambdaUpdateWrapper<SysUser>()
            .eq(SysUser::getId, userId)
            .set(SysUser::getPasswordHash, passwordSupport.hash(newPlain))
            .set(SysUser::getPasswordChangedAt, LocalDateTime.now())
            .set(SysUser::getMustChangePassword, 0)
            .set(SysUser::getUpdatedBy, userId);
    userMapper.update(null, update);
    // 4. 改密后踢掉该账号全部会话（对齐 gozero，旧 token 立即失效）
    StpUtil.logout(userId);
  }

  /** 忘记密码-发送重置链接（公开）：不暴露邮箱是否注册。 */
  public void forgotSendCode(ForgotSendCodeReq req) {
    // 1. 校验图形验证码
    if (!captchaSupport.verify(req.getCaptchaId(), req.getCaptchaCode())) {
      throw BizException.badRequest("验证码错误");
    }
    String email = OtpSupport.normalizeEmail(req.getEmail());
    if (!OtpSupport.validEmail(email)) {
      throw BizException.badRequest("邮箱格式不正确");
    }
    // 2. 查邮箱对应账号；不存在也静默成功，防枚举
    SysUser user =
        userMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getEmail, email));
    if (user == null) {
      log.info("忘记密码申请：邮箱未注册 email={}", email);
      return;
    }
    // 3. 签发一次性重置令牌并落 Redis（值为邮箱，对齐 gozero）
    String token = IdUtil.fastSimpleUUID();
    redis.opsForValue().set(RESET_KEY_PREFIX + token, email, Duration.ofSeconds(RESET_TTL_SECONDS));
    // 4. 邮件投递演示桩：真实环境替换为邮件服务调用
    log.info(
        "[EMAIL-STUB] 发送找回密码邮件 email={} reset_url={}/forgot-password?token={}",
        email,
        StrUtil.removeSuffix(frontendBaseUrl, "/"),
        token);
  }

  /** 忘记密码-重置（公开）：令牌一次性原子消费（GETDEL）。 */
  public void forgotReset(ForgotResetReq req) {
    // 1. 原子消费令牌，值为绑定邮箱
    String token = StrUtil.trimToEmpty(req.getToken());
    String key = RESET_KEY_PREFIX + token;
    String email = redis.opsForValue().getAndDelete(key);
    if (StrUtil.isBlank(email)) {
      throw BizException.badRequest("重置链接无效或已过期");
    }
    // 2. 按邮箱定位用户
    SysUser user =
        userMapper.selectOne(
            new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getEmail, OtpSupport.normalizeEmail(email)));
    if (user == null) {
      throw BizException.badRequest("重置链接无效或已过期");
    }
    long userId = user.getId();
    // 3. 校验新密码策略与历史防复用
    String newPlain = pwdCipher.decryptPassword(req.getNewPassword());
    passwordSupport.validatePolicy(newPlain);
    passwordSupport.checkSysHistoryAndSave(userId, user.getPasswordHash(), newPlain);
    // 4. 更新密码并清除锁定与失败计数
    LambdaUpdateWrapper<SysUser> update =
        new LambdaUpdateWrapper<SysUser>()
            .eq(SysUser::getId, userId)
            .set(SysUser::getPasswordHash, passwordSupport.hash(newPlain))
            .set(SysUser::getPasswordChangedAt, LocalDateTime.now())
            .set(SysUser::getMustChangePassword, 0)
            .set(SysUser::getFailCount, 0)
            .set(SysUser::getLockedUntil, null)
            .set(SysUser::getUpdatedBy, userId);
    userMapper.update(null, update);
    // 5. 重置后吊销该用户全部会话
    StpUtil.logout(userId);
  }
}
