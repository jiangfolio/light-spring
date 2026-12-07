package io.github.jiangbyte.light.system.modular.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.system.core.support.CaptchaSupport;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.system.core.support.OtpSupport;
import io.github.jiangbyte.light.system.modular.auth.dto.AuthDtos.BindEmailConfirmReq;
import io.github.jiangbyte.light.system.modular.auth.dto.AuthDtos.BindEmailSendReq;
import io.github.jiangbyte.light.system.modular.auth.dto.AuthDtos.SendEmailCodeReq;
import io.github.jiangbyte.light.system.modular.user.entity.SysUser;
import io.github.jiangbyte.light.system.modular.user.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 邮箱绑定与邮箱登录验证码。 */
@Service
@RequiredArgsConstructor
public class AuthEmailService {

  private final SysUserMapper userMapper;
  private final CaptchaSupport captchaSupport;
  private final OtpSupport otpSupport;

  /** 发送邮箱登录验证码（公开端点，图形验证码前置）。 */
  public void sendLoginCode(SendEmailCodeReq req) {
    // 1. 校验图形验证码，防脚本刷
    if (!captchaSupport.verify(req.getCaptchaId(), req.getCaptchaCode())) {
      throw BizException.badRequest("验证码错误");
    }
    // 2. 校验邮箱格式并发送
    String email = OtpSupport.normalizeEmail(req.getEmail());
    if (!OtpSupport.validEmail(email)) {
      throw BizException.badRequest("邮箱格式不正确");
    }
    otpSupport.send(OtpSupport.SCENE_LOGIN, email);
  }

  /** 绑定邮箱-发送验证码。 */
  public void sendBindCode(BindEmailSendReq req) {
    // 1. 校验图形验证码
    if (!captchaSupport.verify(req.getCaptchaId(), req.getCaptchaCode())) {
      throw BizException.badRequest("验证码错误");
    }
    // 2. 校验邮箱格式
    String email = OtpSupport.normalizeEmail(req.getEmail());
    if (!OtpSupport.validEmail(email)) {
      throw BizException.badRequest("邮箱格式不正确");
    }
    // 3. 邮箱不能已被其他账号占用
    assertEmailFree(email, CurrentUser.userId());
    // 4. 发送绑定验证码
    otpSupport.send(OtpSupport.SCENE_BIND, email);
  }

  /** 绑定邮箱-确认：校验验证码后写入当前用户邮箱。 */
  public void bindConfirm(BindEmailConfirmReq req) {
    // 1. 校验邮箱与验证码
    String email = OtpSupport.normalizeEmail(req.getEmail());
    if (!OtpSupport.validEmail(email)) {
      throw BizException.badRequest("邮箱格式不正确");
    }
    if (!otpSupport.verify(OtpSupport.SCENE_BIND, email, req.getOtpCode())) {
      throw BizException.badRequest("验证码错误或已失效");
    }
    // 2. 邮箱不能已被其他账号占用
    long userId = CurrentUser.userId();
    assertEmailFree(email, userId);
    // 3. 更新当前用户邮箱
    SysUser patch = new SysUser();
    patch.setId(userId);
    patch.setEmail(email);
    patch.setUpdatedBy(userId);
    userMapper.updateById(patch);
  }

  /** 邮箱占用检查：允许本人重复提交，其他账号占用则拒绝。 */
  private void assertEmailFree(String email, long selfUserId) {
    SysUser owner =
        userMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getEmail, email));
    if (owner != null && !owner.getId().equals(selfUserId)) {
      throw BizException.badRequest("该邮箱已被其他账号绑定");
    }
  }
}
