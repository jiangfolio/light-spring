package com.jiangbyte.light.system.modular.profile.service;

import cn.hutool.core.util.StrUtil;
import com.jiangbyte.light.common.exception.BizException;
import com.jiangbyte.light.system.core.support.CurrentUser;
import com.jiangbyte.light.system.core.support.DateText;
import com.jiangbyte.light.system.modular.org.entity.SysOrg;
import com.jiangbyte.light.system.modular.org.mapper.SysOrgMapper;
import com.jiangbyte.light.system.modular.profile.dto.ProfileDtos.ProfileMeResp;
import com.jiangbyte.light.system.modular.profile.dto.ProfileDtos.ProfileUpdateReq;
import com.jiangbyte.light.system.modular.user.entity.SysUser;
import com.jiangbyte.light.system.modular.user.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 个人中心：当前用户信息与昵称维护。 */
@Service
@RequiredArgsConstructor
public class ProfileService {

  private final SysUserMapper userMapper;
  private final SysOrgMapper orgMapper;

  /** 当前用户信息（含组织名）。 */
  public ProfileMeResp me() {
    // 1. 取当前用户
    SysUser user = userMapper.selectById(CurrentUser.userId());
    if (user == null) {
      throw BizException.unauthorized("用户不存在");
    }
    // 2. 组织名兜底空串（组织可能已被清理）
    String orgName = "";
    if (user.getOrgId() != null && user.getOrgId() > 0) {
      SysOrg org = orgMapper.selectById(user.getOrgId());
      orgName = org == null ? "" : StrUtil.blankToDefault(org.getName(), "");
    }
    // 3. 组装响应
    ProfileMeResp resp = new ProfileMeResp();
    resp.setId(String.valueOf(user.getId()));
    resp.setOrgId(String.valueOf(user.getOrgId()));
    resp.setOrgName(orgName);
    resp.setUsername(user.getUsername());
    resp.setNickname(user.getNickname());
    resp.setAvatar(user.getAvatar());
    resp.setStatus(String.valueOf(user.getStatus()));
    resp.setCreatedAt(DateText.format(user.getCreatedAt()));
    resp.setUpdatedAt(DateText.format(user.getUpdatedAt()));
    return resp;
  }

  /** 更新当前用户昵称。 */
  public void update(ProfileUpdateReq req) {
    // 1. 列级更新昵称
    SysUser patch = new SysUser();
    patch.setId(CurrentUser.userId());
    patch.setNickname(req.getNickname().trim());
    patch.setUpdatedBy(CurrentUser.userId());
    userMapper.updateById(patch);
  }
}
