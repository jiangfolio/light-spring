package com.jiangbyte.light.portal.modular.profile.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.jiangbyte.light.common.exception.BizException;
import com.jiangbyte.light.portal.modular.bizuser.entity.BizUser;
import com.jiangbyte.light.portal.modular.bizuser.mapper.BizUserMapper;
import com.jiangbyte.light.portal.modular.profile.dto.MeResp;
import com.jiangbyte.light.portal.modular.profile.dto.ProfileUpdateReq;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 门户个人中心：当前用户信息与昵称更新。 */
@Service
@RequiredArgsConstructor
public class ProfileManageService {

  /** 时间展示格式 */
  private static final DateTimeFormatter TIME_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  /** 昵称长度上限（表字段 VARCHAR(64)） */
  private static final int NICKNAME_MAX = 64;

  private final BizUserMapper bizUserMapper;

  /** 当前登录用户信息。 */
  public MeResp me() {
    // 1. 取当前登录用户，记录缺失按未登录处理
    BizUser user = requireCurrentUser();
    // 2. 组装响应：数字与时间统一按字符串输出
    MeResp resp = new MeResp();
    resp.setId(String.valueOf(user.getId()));
    resp.setUsername(user.getUsername());
    resp.setNickname(user.getNickname());
    resp.setAvatar(StrUtil.blankToDefault(user.getAvatar(), ""));
    resp.setEmail(user.getEmail() == null ? "" : user.getEmail());
    resp.setStatus(user.getStatus() == null ? "" : String.valueOf(user.getStatus()));
    resp.setCreatedAt(formatTime(user.getCreatedAt()));
    resp.setUpdatedAt(formatTime(user.getUpdatedAt()));
    return resp;
  }

  /** 更新当前用户昵称。 */
  public void update(ProfileUpdateReq req) {
    // 1. 昵称必填、去空白并校验长度
    String nickname = req == null ? "" : StrUtil.trimToEmpty(req.getNickname());
    if (StrUtil.isBlank(nickname)) {
      throw BizException.badRequest("昵称不能为空");
    }
    if (nickname.length() > NICKNAME_MAX) {
      throw BizException.badRequest("昵称长度不能超过 " + NICKNAME_MAX + " 个字符");
    }
    // 2. 当前用户必须存在
    requireCurrentUser();
    // 3. 主键条件更新昵称（只写目标列，避免整行覆盖）
    BizUser upd = new BizUser();
    upd.setId(StpUtil.getLoginIdAsLong());
    upd.setNickname(nickname);
    upd.setUpdatedAt(LocalDateTime.now());
    bizUserMapper.updateById(upd);
  }

  /** 读取当前登录用户，不存在按未登录拒绝。 */
  private BizUser requireCurrentUser() {
    BizUser user = bizUserMapper.selectById(StpUtil.getLoginIdAsLong());
    if (user == null) {
      throw BizException.unauthorized("未登录或登录已失效");
    }
    return user;
  }

  /** 格式化时间展示（空值兜底空串）。 */
  private String formatTime(LocalDateTime time) {
    return time == null ? "" : TIME_FORMAT.format(time);
  }
}
