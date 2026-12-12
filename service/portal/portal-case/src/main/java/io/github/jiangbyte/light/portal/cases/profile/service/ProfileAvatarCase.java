package io.github.jiangbyte.light.portal.cases.profile.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.infrastructure.storage.FileTypeValidator;
import io.github.jiangbyte.light.infrastructure.storage.ObjectKeys;
import io.github.jiangbyte.light.infrastructure.storage.StorageManager;
import io.github.jiangbyte.light.portal.api.profile.dto.ProfileAvatarUpdateReq;
import io.github.jiangbyte.light.portal.domain.profile.adapter.repository.IProfileRepository;
import io.github.jiangbyte.light.portal.domain.profile.model.entity.ProfileAvatarFileEntity;
import io.github.jiangbyte.light.portal.domain.profile.model.entity.ProfileEntity;
import io.github.jiangbyte.light.portal.domain.profile.service.IProfileService;
import io.github.jiangbyte.light.portal.domain.shared.adapter.port.IAuditPort;
import io.github.jiangbyte.light.portal.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.types.util.IdUtil;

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
 * 门户头像：公开读图与 object_key 更新（对齐 gozero：归属 + biz_type=avatar + biz/ 前缀）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileAvatarCase implements IProfileAvatarCase {

    private final IProfileRepository repository;
    private final IProfileService domain;
    private final ICurrentUserPort currentUser;
    private final IAuditPort auditPort;
    private final StorageManager storageManager;

    /**
     * 读取用户头像二进制流（内联展示，无需登录；非法 key / 缺失一律 404「头像不存在」）。
     */
    @Override
    public ResponseEntity<Resource> get(String id) {
        // 1. 解析并校验用户 ID
        long userId = IdUtil.requireLong(id, "id");
        ProfileEntity user = repository.findById(userId).orElse(null);
        if (user == null || StrUtil.isBlank(user.getAvatar())) {
            throw BizException.of(404, "头像不存在");
        }
        // 2. 规范化 key 并强制 biz/ 前缀
        String avatarKey;
        try {
            avatarKey = ObjectKeys.normalizeObjectKey(user.getAvatar());
        } catch (BizException ex) {
            throw BizException.of(404, "头像不存在");
        }
        if (!domain.isAvatarObjectKey(avatarKey)) {
            throw BizException.of(404, "头像不存在");
        }
        // 3. 元数据须为 avatar；非法统一 404
        ProfileAvatarFileEntity meta = repository.findAvatarFileByObjectKey(avatarKey).orElse(null);
        if (!domain.isAvatarFile(meta)) {
            throw BizException.of(404, "头像不存在");
        }
        String contentType =
                FileTypeValidator.resolveAvatarContentType(meta.getContentType(), meta.getOriginalName());
        String filename =
                StrUtil.blankToDefault(meta.getOriginalName(), StrUtil.subAfter(avatarKey, '/', true));
        ContentDisposition disposition =
                ContentDisposition.inline()
                        .filename(StrUtil.blankToDefault(filename, "avatar"), StandardCharsets.UTF_8)
                        .build();
        // 4. 取对象字节（local 磁盘流 / s3 对象读取）
        Resource resource;
        long size;
        if (storageManager.isS3()) {
            byte[] bytes;
            try {
                bytes = storageManager.s3().getBytes(avatarKey);
            } catch (BizException ex) {
                throw BizException.of(404, "头像不存在");
            }
            resource = new ByteArrayResource(bytes);
            size = bytes.length;
        } else {
            Path path = storageManager.store().resolveObject(avatarKey);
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
     * 更新当前用户头像 object_key（本人上传且 biz_type=avatar，biz/ 前缀）。
     */
    @Override
    public void update(ProfileAvatarUpdateReq req) {
        // 1. 规范化 key 并强制 biz/ 前缀
        String avatarKey;
        try {
            avatarKey = ObjectKeys.normalizeObjectKey(req == null ? null : req.getAvatar());
        } catch (BizException ex) {
            throw BizException.badRequest("头像 object_key 无效");
        }
        domain.requireAvatarObjectKey(avatarKey);
        long userId = currentUser.userId();
        // 2. 校验文件归属：本人上传、biz_type=avatar、安全图片类型
        ProfileAvatarFileEntity fileRow = repository.findAvatarFileByObjectKey(avatarKey).orElse(null);
        domain.checkAvatarOwnership(fileRow, userId);
        FileTypeValidator.validateAvatarUpload(fileRow.getOriginalName(), fileRow.getContentType());
        // 3. 当前用户必须存在（404）
        ProfileEntity user =
                repository.findById(userId).orElseThrow(() -> BizException.of(404, "用户不存在"));
        String oldKey = StrUtil.trimToEmpty(user.getAvatar());
        if (avatarKey.equals(oldKey)) {
            return;
        }
        // 4. 主键条件更新头像列（写 updated_by）
        repository.updateAvatar(userId, avatarKey);
        auditPort.setSummary("更新头像");
        log.info("头像已更新, userId={}", userId);
        // 5. 尽力清理旧对象
        if (StrUtil.isNotBlank(oldKey)) {
            cleanupOldAvatar(oldKey);
        }
    }

    private void cleanupOldAvatar(String objectKey) {
        try {
            ProfileAvatarFileEntity old = repository.findAvatarFileByObjectKey(objectKey).orElse(null);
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
                repository.deleteAvatarFile(old.getId());
            }
        } catch (Exception ex) {
            log.warn("cleanup old avatar skipped: {}", ex.getMessage());
        }
    }
}
