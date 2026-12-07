package io.github.jiangbyte.light.portal.modular.profile.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.storage.FileTypeValidator;
import io.github.jiangbyte.light.common.storage.StorageManager;
import io.github.jiangbyte.light.common.util.IdUtil;
import io.github.jiangbyte.light.portal.modular.biz.user.entity.BizUser;
import io.github.jiangbyte.light.portal.modular.biz.user.mapper.BizUserMapper;
import io.github.jiangbyte.light.portal.modular.file.entity.BizFile;
import io.github.jiangbyte.light.portal.modular.file.mapper.BizFileMapper;
import io.github.jiangbyte.light.portal.modular.profile.dto.ProfileAvatarUpdateReq;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/** 门户头像：公开读图与 object_key 更新（对齐 gozero：归属 + biz_type=avatar）。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileAvatarService {

  /** 头像 object_key 长度上限（表字段 VARCHAR(512)） */
  private static final int AVATAR_KEY_MAX = 512;

  private final BizUserMapper bizUserMapper;
  private final BizFileMapper bizFileMapper;
  private final StorageManager storageManager;

  /** 读取用户头像二进制流（内联展示，无需登录）。 */
  public ResponseEntity<Resource> get(String id) {
    // 1. 解析并校验用户 ID
    long userId = IdUtil.requireLong(id, "id");
    BizUser user = bizUserMapper.selectById(userId);
    if (user == null) {
      throw BizException.of(404, "用户不存在");
    }
    // 2. 未设置头像按 404
    String avatarKey = StrUtil.trimToEmpty(user.getAvatar());
    if (StrUtil.isBlank(avatarKey)) {
      throw BizException.of(404, "未设置头像");
    }
    // 3. 元数据须为 avatar；非法统一 404
    BizFile meta =
        bizFileMapper.selectOne(
            new LambdaQueryWrapper<BizFile>()
                .eq(BizFile::getObjectKey, avatarKey)
                .last("LIMIT 1"));
    if (meta == null || !"avatar".equals(StrUtil.trimToEmpty(meta.getBizType()))) {
      throw BizException.of(404, "头像不存在");
    }
    String contentType =
        FileTypeValidator.resolveAvatarContentType(meta.getContentType(), meta.getOriginalName());
    Path path = storageManager.store().resolveObject(avatarKey);
    if (!Files.isRegularFile(path)) {
      throw BizException.of(404, "头像不存在");
    }
    long size;
    try {
      size = Files.size(path);
    } catch (IOException ex) {
      throw BizException.system("读取头像失败");
    }
    String filename =
        StrUtil.blankToDefault(meta.getOriginalName(), StrUtil.subAfter(avatarKey, '/', true));
    ContentDisposition disposition =
        ContentDisposition.inline()
            .filename(StrUtil.blankToDefault(filename, "avatar"), StandardCharsets.UTF_8)
            .build();
    return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType(contentType))
        .contentLength(size)
        .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
        .header("X-Content-Type-Options", "nosniff")
        .body(new FileSystemResource(path));
  }

  /** 更新当前用户头像 object_key（本人上传且 biz_type=avatar）。 */
  public void update(ProfileAvatarUpdateReq req) {
    // 1. object_key 必填、长度与保留前缀校验
    String avatarKey = StrUtil.trimToEmpty(req == null ? null : req.getAvatar());
    if (StrUtil.isBlank(avatarKey)) {
      throw BizException.badRequest("avatar 不能为空");
    }
    if (avatarKey.length() > AVATAR_KEY_MAX) {
      throw BizException.badRequest("avatar 过长");
    }
    storageManager.store().objectPath(avatarKey);
    long userId = StpUtil.getLoginIdAsLong();
    // 2. 校验文件归属：本人上传、biz_type=avatar、安全图片类型
    BizFile fileRow =
        bizFileMapper.selectOne(
            new LambdaQueryWrapper<BizFile>()
                .eq(BizFile::getObjectKey, avatarKey)
                .last("LIMIT 1"));
    if (fileRow == null) {
      throw BizException.badRequest("头像文件不存在，请先上传");
    }
    if (fileRow.getCreatedBy() == null || fileRow.getCreatedBy() != userId) {
      throw BizException.forbidden("无权使用该文件作为头像");
    }
    if (!"avatar".equals(StrUtil.trimToEmpty(fileRow.getBizType()))) {
      throw BizException.badRequest("请上传 biz_type=avatar 的文件");
    }
    FileTypeValidator.validateAvatarUpload(fileRow.getOriginalName(), fileRow.getContentType());
    // 3. 当前用户必须存在
    BizUser user = bizUserMapper.selectById(userId);
    if (user == null) {
      throw BizException.unauthorized("未登录或登录已失效");
    }
    String oldKey = StrUtil.trimToEmpty(user.getAvatar());
    if (avatarKey.equals(oldKey)) {
      return;
    }
    // 4. 主键条件更新头像列
    BizUser upd = new BizUser();
    upd.setId(userId);
    upd.setAvatar(avatarKey);
    upd.setUpdatedAt(LocalDateTime.now());
    bizUserMapper.updateById(upd);
    log.info("头像已更新, userId={}", userId);
    // 5. 尽力清理旧对象
    if (StrUtil.isNotBlank(oldKey) && !avatarKey.equals(oldKey)) {
      cleanupOldAvatar(oldKey);
    }
  }

  private void cleanupOldAvatar(String objectKey) {
    try {
      BizFile old =
          bizFileMapper.selectOne(
              new LambdaQueryWrapper<BizFile>()
                  .eq(BizFile::getObjectKey, objectKey)
                  .last("LIMIT 1"));
      try {
        Path path = storageManager.store().resolveObject(objectKey);
        if (Files.isRegularFile(path)) {
          FileUtil.del(path.toFile());
        }
      } catch (Exception ex) {
        log.warn("delete old avatar object failed: {}", ex.getMessage());
      }
      if (old != null && old.getId() != null) {
        bizFileMapper.deleteById(old.getId());
      }
    } catch (Exception ex) {
      log.warn("cleanup old avatar skipped: {}", ex.getMessage());
    }
  }
}
