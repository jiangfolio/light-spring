package io.github.jiangbyte.light.portal.cases.file.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.infrastructure.storage.StorageManager;
import io.github.jiangbyte.light.types.util.IdUtil;
import io.github.jiangbyte.light.portal.api.file.dto.FileDownloadUrlResp;
import io.github.jiangbyte.light.portal.domain.file.adapter.repository.IFileRepository;
import io.github.jiangbyte.light.portal.domain.file.model.entity.BizFileEntity;
import io.github.jiangbyte.light.portal.domain.shared.adapter.port.ICurrentUserPort;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/**
 * 门户文件流式下载：download（附件形态）与 public（内联形态）共用， 元信息（Content-Type / 原始文件名）取自 biz_file；不走统一 JSON 包络。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileDownloadCase implements IFileDownloadCase {

    /**
     * 缺省二进制流类型
     */
    private static final MediaType DEFAULT_CONTENT_TYPE = MediaType.APPLICATION_OCTET_STREAM;

    /**
     * 签名下载 URL 默认有效期（秒）
     */
    private static final long DOWNLOAD_URL_TTL_SECONDS = 900;

    private final StorageManager storageManager;
    private final IFileRepository repository;
    private final ICurrentUserPort currentUser;

    /**
     * 签名下载：缺签 / 验签失败 → 403；通过后按附件流返回。
     */
    @Override
    public ResponseEntity<Resource> streamWithSignature(
            String key, String expires, String method, String sig, boolean attachment) {
        // 1. 无签名参数直接拒绝（对齐 gozero 裸 download）
        if (StrUtil.isBlank(expires) || StrUtil.isBlank(method) || StrUtil.isBlank(sig)) {
            throw BizException.forbidden("缺少签名参数");
        }
        long expiresAt;
        try {
            expiresAt = Long.parseLong(expires.trim());
        } catch (Exception ex) {
            throw BizException.forbidden("签名无效或已过期");
        }
        // 2. HMAC 验签
        try {
            storageManager.store().verifySignature(method, key, expiresAt, sig);
        } catch (BizException ex) {
            throw BizException.forbidden(ex.getMessage());
        }
        return stream(key, attachment);
    }

    /**
     * 公开访问：非公开对象拒绝。
     */
    @Override
    public ResponseEntity<Resource> streamPublic(String key) {
        BizFileEntity meta = findMeta(key);
        // access_mode：public 才可匿名；其余一律拒绝
        String mode = meta == null ? null : StrUtil.trimToEmpty(meta.getAccessMode());
        if (!"public".equalsIgnoreCase(mode) && !"1".equals(mode)) {
            throw BizException.forbidden("文件未公开");
        }
        return stream(key, false);
    }

    /**
     * 流式返回对象内容。
     *
     * @param key        对象存储键
     * @param attachment true 附件下载（application/octet-stream + attachment）；false 内联展示（按元信息
     *                   Content-Type）
     */
    @Override
    public ResponseEntity<Resource> stream(String key, boolean attachment) {
        // S3 下载走预签名直链，服务端不提供字节流端点
        if (storageManager.isS3()) {
            throw BizException.of(404, "文件不存在");
        }
        // 1. 校验 key 非空并解析物理路径，对象缺失/为目录按 404 业务码返回
        if (StrUtil.isBlank(key)) {
            throw BizException.badRequest("key 不能为空");
        }
        Path path = storageManager.store().resolveObject(key);
        if (!Files.isRegularFile(path)) {
            throw BizException.of(404, "文件不存在");
        }
        // 2. 依据下载语义决定内容类型与 Content-Disposition（元信息取自 biz_file）
        long size;
        try {
            size = Files.size(path);
        } catch (IOException ex) {
            log.error("读取文件大小失败, key={}", key, ex);
            throw BizException.system("读取文件失败");
        }
        BizFileEntity meta = findMeta(key);
        MediaType contentType = attachment ? DEFAULT_CONTENT_TYPE : resolveContentType(meta);
        ContentDisposition disposition =
                (attachment ? ContentDisposition.attachment() : ContentDisposition.inline())
                        .filename(resolveFilename(key, meta), StandardCharsets.UTF_8)
                        .build();
        // 3. 以文件资源流式返回，避免整包载入内存
        return ResponseEntity.ok()
                .contentType(contentType)
                .contentLength(size)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(new FileSystemResource(path));
    }

    /**
     * 按文件记录 ID 生成限时签名下载 URL（仅记录归属人可取）。
     */
    @Override
    public FileDownloadUrlResp downloadUrl(String id) {
        // 1. 解析并校验文件记录 ID
        long fileId = IdUtil.requireLong(id, "id");
        long userId = currentUser.userId();
        // 2. 查元数据记录，不存在按 404 处理
        BizFileEntity file = repository.findById(fileId);
        if (file == null) {
            throw BizException.of(404, "文件不存在");
        }
        // 3. 归属校验：非本人上传的文件不发放下载 URL（防水平越权）
        if (file.getCreatedBy() == null || file.getCreatedBy() != userId) {
            throw BizException.forbidden("无权访问该文件");
        }
        // 4. S3：public 直链否则预签名 GET
        FileDownloadUrlResp resp = new FileDownloadUrlResp();
        if (storageManager.isS3()) {
            if (storageManager.settings().isPublicAccess()) {
                resp.setDownloadUrl(storageManager.settings().assemblePublicUrl(file.getObjectKey()));
                resp.setExpiresAt("0");
                return resp;
            }
            long sec = storageManager.settings().getS3PresignExpireSeconds();
            if (sec <= 0) {
                sec = 900;
            }
            resp.setDownloadUrl(
                    storageManager.s3().presignGet(file.getObjectKey(), java.time.Duration.ofSeconds(sec)));
            resp.setExpiresAt(String.valueOf(Instant.now().getEpochSecond() + sec));
            return resp;
        }
        // 5. 本地：对对象 key 做 HMAC 签名生成限时 GET URL（无需登录态，凭签名访问）
        long expiresAt = Instant.now().getEpochSecond() + DOWNLOAD_URL_TTL_SECONDS;
        String url = storageManager.store().signUrl("GET", file.getObjectKey(), expiresAt);
        resp.setDownloadUrl(url);
        resp.setExpiresAt(String.valueOf(expiresAt));
        return resp;
    }

    /**
     * 按 object_key 查询元数据记录（唯一键，至多一条）。
     */
    private BizFileEntity findMeta(String objectKey) {
        return repository.findByObjectKey(objectKey);
    }

    /**
     * 解析展示用 Content-Type：优先取 biz_file 记录，非法值回落为二进制流。
     */
    private MediaType resolveContentType(BizFileEntity meta) {
        String contentType = meta == null ? null : meta.getContentType();
        if (StrUtil.isBlank(contentType)) {
            return DEFAULT_CONTENT_TYPE;
        }
        try {
            return MediaType.parseMediaType(contentType);
        } catch (Exception ex) {
            // 非法 Content-Type 不阻断下载，回落为二进制流
            return DEFAULT_CONTENT_TYPE;
        }
    }

    /**
     * 解析展示文件名：优先元数据原始文件名，兜底取 key 最后一段。
     */
    private String resolveFilename(String key, BizFileEntity meta) {
        if (meta != null && StrUtil.isNotBlank(meta.getOriginalName())) {
            return meta.getOriginalName();
        }
        String name = StrUtil.subAfter(key, '/', true);
        return StrUtil.isBlank(name) ? "file" : name;
    }
}
