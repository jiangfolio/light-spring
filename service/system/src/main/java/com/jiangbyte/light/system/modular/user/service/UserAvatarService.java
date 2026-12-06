package com.jiangbyte.light.system.modular.user.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiangbyte.light.common.exception.BizException;
import com.jiangbyte.light.common.storage.StorageManager;
import com.jiangbyte.light.system.core.support.CurrentUser;
import com.jiangbyte.light.system.modular.file.entity.SysFile;
import com.jiangbyte.light.system.modular.file.mapper.SysFileMapper;
import com.jiangbyte.light.system.modular.user.dto.UserDtos.UserAvatarUpdateReq;
import com.jiangbyte.light.system.modular.user.entity.SysUser;
import com.jiangbyte.light.system.modular.user.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/** 用户头像：公开读流（不走 JSON 包络）与 object_key 更新。 */
@Service
@RequiredArgsConstructor
public class UserAvatarService {

  private final SysUserMapper userMapper;
  private final SysFileMapper fileMapper;
  private final StorageManager storageManager;

  /** 读取用户头像二进制流（公开端点，直接回图片）。 */
  public ResponseEntity<byte[]> avatar(String idRaw) {
    // 1. 校验用户存在
    long userId;
    try {
      userId = Long.parseLong(StrUtil.trimToEmpty(idRaw));
    } catch (NumberFormatException ex) {
      throw BizException.badRequest("id 无效");
    }
    SysUser user = userMapper.selectById(userId);
    if (user == null) {
      throw BizException.badRequest("用户不存在");
    }
    // 2. 未设置头像按空态处理
    if (StrUtil.isBlank(user.getAvatar())) {
      throw BizException.badRequest("用户未设置头像");
    }
    String objectKey = user.getAvatar();
    // 3. 对象不存在（已被清理）同样按空态处理
    if (!storageManager.store().exists(objectKey)) {
      throw BizException.badRequest("头像不存在");
    }
    byte[] content = storageManager.store().getBytes(objectKey);
    // 4. 优先取上传时记录的 Content-Type，缺失时按扩展名探测
    SysFile meta =
        fileMapper.selectOne(
            new LambdaQueryWrapper<SysFile>()
                .select(SysFile::getContentType, SysFile::getOriginalName)
                .eq(SysFile::getObjectKey, objectKey));
    String contentType =
        meta != null && StrUtil.isNotBlank(meta.getContentType())
            ? meta.getContentType()
            : FileUtil.getMimeType(objectKey);
    return ResponseEntity.ok()
        .contentType(
            MediaType.parseMediaType(
                StrUtil.blankToDefault(contentType, "application/octet-stream")))
        .body(content);
  }

  /** 更新当前登录用户头像 object_key。 */
  public void update(UserAvatarUpdateReq req) {
    // 1. 校验 object_key 合法（防路径穿越）
    storageManager.store().objectPath(req.getAvatar().trim());
    // 2. 列级更新当前用户头像
    SysUser patch = new SysUser();
    patch.setId(CurrentUser.userId());
    patch.setAvatar(req.getAvatar().trim());
    patch.setUpdatedBy(CurrentUser.userId());
    userMapper.updateById(patch);
  }
}
