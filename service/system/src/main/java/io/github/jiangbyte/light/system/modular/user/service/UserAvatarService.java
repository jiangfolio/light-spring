package io.github.jiangbyte.light.system.modular.user.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.audit.AuditSummary;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.storage.FileTypeValidator;
import io.github.jiangbyte.light.common.storage.ObjectKeys;
import io.github.jiangbyte.light.common.storage.StorageManager;
import io.github.jiangbyte.light.system.modular.file.entity.SysFile;
import io.github.jiangbyte.light.system.modular.file.mapper.SysFileMapper;
import io.github.jiangbyte.light.system.modular.user.dto.UserAvatarUpdateReq;
import io.github.jiangbyte.light.system.modular.user.entity.SysUser;
import io.github.jiangbyte.light.system.modular.user.mapper.SysUserMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/**
 * 用户头像：公开读流（不走 JSON 包络）与 object_key 更新（对齐 gozero）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserAvatarService {

    /**
     * 系统头像对象键前缀。
     */
    private static final String SYS_PREFIX = "sys/";

    private final SysUserMapper userMapper;
    private final SysFileMapper fileMapper;
    private final StorageManager storageManager;

    /**
     * 读取用户头像二进制流（公开端点；非法 key / 缺失一律 404「头像不存在」）。
     */
    public ResponseEntity<Resource> avatar(String idRaw) {
        // 1. 校验 id 与用户
        long userId;
        try {
            userId = Long.parseLong(StrUtil.trimToEmpty(idRaw));
        } catch (NumberFormatException ex) {
            throw BizException.badRequest("id 无效");
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null || StrUtil.isBlank(user.getAvatar())) {
            throw BizException.of(404, "头像不存在");
        }
        // 2. 规范化 key 并强制 sys/ 前缀（非法 → 404 头像不存在，避免探测）
        String objectKey;
        try {
            objectKey = ObjectKeys.normalizeObjectKey(user.getAvatar());
        } catch (BizException ex) {
            throw BizException.of(404, "头像不存在");
        }
        if (!objectKey.startsWith(SYS_PREFIX)) {
            throw BizException.of(404, "头像不存在");
        }
        // 3. 元数据须为 avatar 类型；非法类型统一 404 口径
        SysFile meta =
                fileMapper.selectOne(
                        new LambdaQueryWrapper<SysFile>()
                                .select(
                                        SysFile::getContentType,
                                        SysFile::getOriginalName,
                                        SysFile::getBizType,
                                        SysFile::getObjectKey)
                                .eq(SysFile::getObjectKey, objectKey)
                                .last("LIMIT 1"));
        if (meta == null || !"avatar".equals(StrUtil.trimToEmpty(meta.getBizType()))) {
            throw BizException.of(404, "头像不存在");
        }
        String contentType =
                FileTypeValidator.resolveAvatarContentType(meta.getContentType(), meta.getOriginalName());
        String filename =
                StrUtil.blankToDefault(meta.getOriginalName(), StrUtil.subAfter(objectKey, '/', true));
        ContentDisposition disposition =
                ContentDisposition.inline()
                        .filename(StrUtil.blankToDefault(filename, "avatar"), StandardCharsets.UTF_8)
                        .build();
        // 4. 取对象字节（local 走磁盘流，s3 走对象读取）
        Resource resource;
        long size;
        if (storageManager.isS3()) {
            byte[] bytes;
            try {
                bytes = storageManager.s3().getBytes(objectKey);
            } catch (BizException ex) {
                throw BizException.of(404, "头像不存在");
            }
            resource = new ByteArrayResource(bytes);
            size = bytes.length;
        } else {
            Path path = storageManager.store().resolveObject(objectKey);
            if (!Files.isRegularFile(path)) {
                throw BizException.of(404, "头像不存在");
            }
            try {
                size = Files.size(path);
            } catch (IOException ex) {
                throw BizException.system("读取头像失败");
            }
            resource = new FileSystemResource(path);
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .contentLength(size)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(resource);
    }

    /**
     * 更新当前登录用户头像 object_key（本人上传且 biz_type=avatar）。
     */
    public void update(UserAvatarUpdateReq req) {
        // 1. 规范化 key 并强制 sys/ 前缀（非法 → 400 头像 object_key 无效）
        String objectKey;
        try {
            objectKey = ObjectKeys.normalizeObjectKey(req == null ? null : req.getAvatar());
        } catch (BizException ex) {
            throw BizException.badRequest("头像 object_key 无效");
        }
        if (!objectKey.startsWith(SYS_PREFIX)) {
            throw BizException.badRequest("头像 object_key 无效");
        }
        long uid = CurrentUser.userId();
        // 2. 校验文件归属：本人上传、biz_type=avatar、安全图片类型
        SysFile fileRow =
                fileMapper.selectOne(
                        new LambdaQueryWrapper<SysFile>().eq(SysFile::getObjectKey, objectKey).last("LIMIT 1"));
        if (fileRow == null) {
            throw BizException.badRequest("头像文件不存在，请先上传");
        }
        if (fileRow.getCreatedBy() == null || fileRow.getCreatedBy() != uid) {
            throw BizException.forbidden("无权使用该文件作为头像");
        }
        if (!"avatar".equals(StrUtil.trimToEmpty(fileRow.getBizType()))) {
            throw BizException.badRequest("请上传 biz_type=avatar 的文件");
        }
        FileTypeValidator.validateAvatarUpload(fileRow.getOriginalName(), fileRow.getContentType());
        // 3. 落库新头像，记录旧 key
        SysUser user = userMapper.selectById(uid);
        if (user == null) {
            throw BizException.of(404, "用户不存在");
        }
        String oldKey = StrUtil.trimToEmpty(user.getAvatar());
        if (objectKey.equals(oldKey)) {
            return;
        }
        SysUser patch = new SysUser();
        patch.setId(uid);
        patch.setAvatar(objectKey);
        patch.setUpdatedBy(uid);
        userMapper.updateById(patch);
        AuditSummary.set("更新头像");
        // 4. 尽力硬删旧头像对象与元数据（失败不影响主流程）
        if (StrUtil.isNotBlank(oldKey)) {
            cleanupOldAvatar(oldKey);
        }
    }

    private void cleanupOldAvatar(String objectKey) {
        try {
            SysFile old =
                    fileMapper.selectOne(
                            new LambdaQueryWrapper<SysFile>()
                                    .eq(SysFile::getObjectKey, objectKey)
                                    .last("LIMIT 1"));
            try {
                if (storageManager.isS3()) {
                    storageManager.s3().delete(objectKey);
                } else {
                    Path path = storageManager.store().resolveObject(objectKey);
                    if (Files.isRegularFile(path)) {
                        FileUtil.del(path.toFile());
                    }
                }
            } catch (Exception ex) {
                log.warn("delete old avatar object failed: {}", ex.getMessage());
            }
            if (old != null && old.getId() != null) {
                fileMapper.deleteById(old.getId());
            }
        } catch (Exception ex) {
            log.warn("cleanup old avatar skipped: {}", ex.getMessage());
        }
    }
}
