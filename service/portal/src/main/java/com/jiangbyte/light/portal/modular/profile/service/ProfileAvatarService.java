package com.jiangbyte.light.portal.modular.profile.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.jiangbyte.light.common.exception.BizException;
import com.jiangbyte.light.common.storage.StorageManager;
import com.jiangbyte.light.common.util.IdUtil;
import com.jiangbyte.light.portal.modular.bizuser.entity.BizUser;
import com.jiangbyte.light.portal.modular.bizuser.mapper.BizUserMapper;
import com.jiangbyte.light.portal.modular.file.service.FileDownloadService;
import com.jiangbyte.light.portal.modular.profile.dto.ProfileAvatarUpdateReq;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/** 门户头像：公开读图（按用户 ID 定位）与 object_key 更新。 头像对象先走文件分片上传，本模块只负责绑定与展示。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileAvatarService {

  /** 头像 object_key 长度上限（表字段 VARCHAR(512)） */
  private static final int AVATAR_KEY_MAX = 512;

  private final BizUserMapper bizUserMapper;
  private final FileDownloadService fileDownloadService;
  private final StorageManager storageManager;

  /** 读取用户头像二进制流（内联展示，无需登录）。 */
  public ResponseEntity<Resource> get(String id) {
    // 1. 解析并校验用户 ID，用户不存在按 404 处理
    long userId = IdUtil.requireLong(id, "id");
    BizUser user = bizUserMapper.selectById(userId);
    if (user == null) {
      throw BizException.of(404, "用户不存在");
    }
    // 2. 未设置头像按 404 处理（前端回落展示默认占位）
    String avatarKey = StrUtil.trimToEmpty(user.getAvatar());
    if (StrUtil.isBlank(avatarKey)) {
      throw BizException.of(404, "未设置头像");
    }
    // 3. 复用文件流链路以内联形态返回头像内容
    return fileDownloadService.stream(avatarKey, false);
  }

  /** 更新当前用户头像 object_key（须为已上传存在的对象）。 */
  public void update(ProfileAvatarUpdateReq req) {
    // 1. object_key 必填、长度与保留前缀校验（存储层对路径穿越有兜底）
    String avatarKey = StrUtil.trimToEmpty(req == null ? null : req.getAvatar());
    if (StrUtil.isBlank(avatarKey)) {
      throw BizException.badRequest("avatar 不能为空");
    }
    if (avatarKey.length() > AVATAR_KEY_MAX) {
      throw BizException.badRequest("avatar 过长");
    }
    if (avatarKey.startsWith(".") || avatarKey.contains("..")) {
      throw BizException.badRequest("avatar 无效");
    }
    // 2. 对象必须已实际存在（先上传后绑定），避免悬空引用
    if (!storageManager.store().exists(avatarKey)) {
      throw BizException.badRequest("头像文件不存在");
    }
    // 3. 当前用户必须存在
    long userId = StpUtil.getLoginIdAsLong();
    if (bizUserMapper.selectById(userId) == null) {
      throw BizException.unauthorized("未登录或登录已失效");
    }
    // 4. 主键条件更新头像列
    BizUser upd = new BizUser();
    upd.setId(userId);
    upd.setAvatar(avatarKey);
    upd.setUpdatedAt(LocalDateTime.now());
    bizUserMapper.updateById(upd);
    log.info("头像已更新, userId={}", userId);
  }
}
