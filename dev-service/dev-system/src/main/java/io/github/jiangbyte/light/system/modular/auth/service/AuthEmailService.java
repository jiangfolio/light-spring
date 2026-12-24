package io.github.jiangbyte.light.system.modular.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.core.CurrentUser;
import io.github.jiangbyte.light.common.core.exception.BizException;
import io.github.jiangbyte.light.system.core.support.CaptchaSupport;
import io.github.jiangbyte.light.system.core.support.OtpSupport;
import io.github.jiangbyte.light.system.modular.auth.param.BindEmailConfirmParam;
import io.github.jiangbyte.light.system.modular.auth.param.BindEmailSendParam;
import io.github.jiangbyte.light.system.modular.auth.param.SendEmailCodeParam;
import io.github.jiangbyte.light.system.modular.user.entity.SysUser;
import io.github.jiangbyte.light.system.modular.user.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import io.github.jiangbyte.light.system.modular.auth.enums.OtpScene;

/**
 * 邮箱绑定与邮箱登录验证码。
 */
@Service
@RequiredArgsConstructor
public class AuthEmailService {

    private final SysUserMapper userMapper;
    private final CaptchaSupport captchaSupport;
    private final OtpSupport otpSupport;

    /**
     * 发送邮箱登录验证码（公开端点，图形验证码前置）。
     */
    public void sendLoginCode(SendEmailCodeParam req) {
        // 1. 校验图形验证码，防脚本刷
        if (!captchaSupport.verify(req.getCaptchaId(), req.getCaptchaCode())) {
            throw BizException.badRequest("验证码错误");
        }
        // 2. 校验邮箱格式与通道
        String email = OtpSupport.normalizeEmail(req.getEmail());
        if (!OtpSupport.validEmail(email)) {
            throw BizException.badRequest("邮箱格式不正确");
        }
        requireEmailChannel(req.getChannel());
        // 3. 查绑定用户：不存在或非启用状态静默成功（不暴露是否注册、不发码）
        SysUser user =
                userMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getEmail, email));
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            return;
        }
        // 4. 发码（含间隔限制）
        otpSupport.send(OtpScene.LOGIN.code(), email);
    }

    /**
     * 绑定邮箱-发送验证码。
     */
    public void sendBindCode(BindEmailSendParam req) {
        // 1. 校验图形验证码
        if (!captchaSupport.verify(req.getCaptchaId(), req.getCaptchaCode())) {
            throw BizException.badRequest("验证码错误");
        }
        // 2. 校验邮箱格式与通道
        String email = OtpSupport.normalizeEmail(req.getEmail());
        if (!OtpSupport.validEmail(email)) {
            throw BizException.badRequest("邮箱格式不正确");
        }
        requireEmailChannel(req.getChannel());
        // 3. 邮箱不能已被其他账号占用
        assertEmailFree(email, CurrentUser.userId());
        // 4. 发送绑定验证码
        otpSupport.send(OtpScene.BIND_EMAIL.code(), email);
    }

    /**
     * 绑定邮箱-确认：校验验证码后写入当前用户邮箱。
     */
    public void bindConfirm(BindEmailConfirmParam req) {
        // 1. 校验邮箱与通道
        String email = OtpSupport.normalizeEmail(req.getEmail());
        if (!OtpSupport.validEmail(email)) {
            throw BizException.badRequest("邮箱格式不正确");
        }
        requireEmailChannel(req.getChannel());
        // 2. 带尝试上限的一次性校验（防暴力猜码）
        if (!otpSupport.verifyCapped(
                OtpScene.BIND_EMAIL.code(), email, req.getOtpCode(), OtpSupport.MAX_BIND_VERIFY_ATTEMPTS)) {
            throw BizException.badRequest("验证码错误或已失效");
        }
        // 3. 邮箱不能已被其他账号占用
        long userId = CurrentUser.userId();
        assertEmailFree(email, userId);
        // 4. 当前用户必须仍存在
        if (userMapper.selectById(userId) == null) {
            throw BizException.of(404, "用户不存在");
        }
        // 5. 更新当前用户邮箱
        SysUser patch = new SysUser();
        patch.setId(userId);
        patch.setEmail(email);
        patch.setUpdatedBy(userId);
        userMapper.updateById(patch);
    }

    /**
     * 通道校验：空值按 email，非 email 拒绝。
     */
    private void requireEmailChannel(String channel) {
        String ch = channel == null ? "" : channel.trim().toLowerCase(java.util.Locale.ROOT);
        if (!ch.isEmpty() && !"email".equals(ch)) {
            throw BizException.badRequest("暂不支持该发送通道");
        }
    }

    /**
     * 邮箱占用检查：允许本人重复提交，其他账号占用则拒绝。
     */
    private void assertEmailFree(String email, long selfUserId) {
        SysUser owner =
                userMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getEmail, email));
        if (owner != null && !owner.getId().equals(selfUserId)) {
            throw BizException.badRequest("该邮箱已被其他账号绑定");
        }
    }
}
