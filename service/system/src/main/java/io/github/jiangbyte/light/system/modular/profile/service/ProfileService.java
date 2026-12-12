package io.github.jiangbyte.light.system.modular.profile.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.common.audit.AuditSummary;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.system.modular.org.entity.SysOrg;
import io.github.jiangbyte.light.system.modular.org.mapper.SysOrgMapper;
import io.github.jiangbyte.light.system.modular.profile.convert.ProfileConvert;
import io.github.jiangbyte.light.system.modular.profile.dto.ProfileMeResp;
import io.github.jiangbyte.light.system.modular.profile.dto.ProfileUpdateReq;
import io.github.jiangbyte.light.system.modular.user.entity.SysUser;
import io.github.jiangbyte.light.system.modular.user.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 个人中心：当前用户信息与昵称维护。
 */
@Service
@RequiredArgsConstructor
public class ProfileService {

    private final SysUserMapper userMapper;
    private final SysOrgMapper orgMapper;
    private final ProfileConvert profileConvert;

    /**
     * 当前用户信息（含组织名）。
     */
    public ProfileMeResp me() {
        // 1. 取当前用户（缺失 404，对齐 gozero）
        SysUser user = userMapper.selectById(CurrentUser.userId());
        if (user == null) {
            throw BizException.of(404, "用户不存在");
        }
        // 2. 组织名兜底空串（组织可能已被清理）
        String orgName = "";
        if (user.getOrgId() != null && user.getOrgId() > 0) {
            SysOrg org = orgMapper.selectById(user.getOrgId());
            orgName = org == null ? "" : StrUtil.blankToDefault(org.getName(), "");
        }
        // 3. MapStruct 组装出站字段，再补组织名
        ProfileMeResp resp = profileConvert.toMe(user);
        resp.setOrgName(orgName);
        return resp;
    }

    /**
     * 更新当前用户昵称：去空白、非空、上限 64 码点、未变化短路。
     */
    public void update(ProfileUpdateReq req) {
        // 1. 归一化与校验（码点计数，避免 emoji 被按 UTF-16 误判）
        String nickname = StrUtil.trimToEmpty(req == null ? null : req.getNickname());
        if (nickname.isEmpty()) {
            throw BizException.badRequest("昵称不能为空");
        }
        if (nickname.codePointCount(0, nickname.length()) > 64) {
            throw BizException.badRequest("昵称长度不能超过 64");
        }
        long uid = CurrentUser.userId();
        // 2. 当前用户必须存在
        SysUser user = userMapper.selectById(uid);
        if (user == null) {
            throw BizException.of(404, "用户不存在");
        }
        // 3. 未变化短路，避免无意义写与 updated_at 抖动
        if (nickname.equals(StrUtil.trimToEmpty(user.getNickname()))) {
            return;
        }
        // 4. 列级更新昵称
        SysUser patch = new SysUser();
        patch.setId(uid);
        patch.setNickname(nickname);
        patch.setUpdatedBy(uid);
        userMapper.updateById(patch);
        AuditSummary.set("更新昵称");
    }
}
