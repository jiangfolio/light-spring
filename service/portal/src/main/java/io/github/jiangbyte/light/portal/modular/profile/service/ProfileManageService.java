package io.github.jiangbyte.light.portal.modular.profile.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.common.audit.AuditSummary;
import io.github.jiangbyte.light.common.auth.SaTokenKits;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.portal.modular.biz.user.entity.BizUser;
import io.github.jiangbyte.light.portal.modular.biz.user.mapper.BizUserMapper;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.portal.modular.profile.result.MeResult;
import io.github.jiangbyte.light.portal.modular.profile.param.ProfileUpdateParam;

import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 门户个人中心：当前用户信息与昵称更新。
 */
@Service
@RequiredArgsConstructor
public class ProfileManageService {

    /**
     * 昵称长度上限（码点，对齐 gozero 64 runes）
     */
    private static final int NICKNAME_MAX = 64;

    private final BizUserMapper bizUserMapper;

    /**
     * 当前登录用户信息。
     */
    public MeResult me() {
        // 1. 取当前登录用户，缺失 404（对齐 gozero）
        BizUser user = requireCurrentUser();
        // 2. 拷贝出站字段，头像/邮箱空串约定
        MeResult resp = BeanUtil.toBean(user, MeResult.class);
        resp.setAvatar(StrUtil.blankToDefault(user.getAvatar(), ""));
        resp.setEmail(user.getEmail() == null ? "" : user.getEmail());
        return resp;
    }

    /**
     * 更新当前用户昵称：去空白、非空、上限 64 码点、未变化短路。
     */
    public void update(ProfileUpdateParam req) {
        // 1. 昵称必填、去空白并按码点校验长度
        String nickname = req == null ? "" : StrUtil.trimToEmpty(req.getNickname());
        if (StrUtil.isBlank(nickname)) {
            throw BizException.badRequest("昵称不能为空");
        }
        if (nickname.codePointCount(0, nickname.length()) > NICKNAME_MAX) {
            throw BizException.badRequest("昵称长度不能超过 " + NICKNAME_MAX);
        }
        // 2. 当前用户必须存在
        BizUser user = requireCurrentUser();
        // 3. 未变化短路
        if (nickname.equals(StrUtil.trimToEmpty(user.getNickname()))) {
            return;
        }
        // 4. 主键条件更新昵称（写 updated_by，避免留旧操作人）
        BizUser upd = new BizUser();
        upd.setId(user.getId());
        upd.setNickname(nickname);
        upd.setUpdatedBy(user.getId());
        upd.setUpdatedAt(LocalDateTime.now());
        bizUserMapper.updateById(upd);
        AuditSummary.set("更新昵称");
    }

    /**
     * 读取当前登录用户，缺失 404。
     */
    private BizUser requireCurrentUser() {
        BizUser user = bizUserMapper.selectById(SaTokenKits.PORTAL.getLoginIdAsLong());
        if (user == null) {
            throw BizException.of(404, "用户不存在");
        }
        return user;
    }
}
