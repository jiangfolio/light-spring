package io.github.jiangbyte.light.system.modular.profile.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.system.modular.org.entity.SysOrg;
import io.github.jiangbyte.light.system.modular.org.mapper.SysOrgMapper;
import io.github.jiangbyte.light.system.modular.profile.convert.ProfileConvert;
import io.github.jiangbyte.light.system.modular.profile.dto.ProfileDtos.ProfileMeResp;
import io.github.jiangbyte.light.system.modular.profile.dto.ProfileDtos.ProfileUpdateReq;
import io.github.jiangbyte.light.system.modular.user.entity.SysUser;
import io.github.jiangbyte.light.system.modular.user.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 个人中心：当前用户信息与昵称维护。 */
@Service
@RequiredArgsConstructor
public class ProfileService {

  private final SysUserMapper userMapper;
  private final SysOrgMapper orgMapper;
  private final ProfileConvert profileConvert;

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
    // 3. MapStruct 组装出站字段，再补组织名
    ProfileMeResp resp = profileConvert.toMe(user);
    resp.setOrgName(orgName);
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
