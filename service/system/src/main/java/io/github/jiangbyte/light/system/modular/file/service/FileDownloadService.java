package io.github.jiangbyte.light.system.modular.file.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.storage.LocalObjectStorage;
import io.github.jiangbyte.light.common.storage.StorageManager;
import io.github.jiangbyte.light.system.modular.file.dto.FileDownloadUrlResp;
import io.github.jiangbyte.light.system.modular.file.entity.SysFile;
import io.github.jiangbyte.light.system.modular.file.mapper.SysFileMapper;
import io.github.jiangbyte.light.system.modular.file.model.FileMeta;
import io.github.jiangbyte.light.system.modular.file.model.FileMetaStore;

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
 * 文件流式下载：download（附件形态）与 public（内联形态）共用，不走向应 JSON 包络。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileDownloadService {

    /**
     * 缺省二进制流类型
     */
    private static final MediaType DEFAULT_CONTENT_TYPE = MediaType.APPLICATION_OCTET_STREAM;

    /**
     * 签名下载 URL 默认有效期（秒）
     */
    private static final long DOWNLOAD_URL_TTL_SECONDS = 900;

    private final StorageManager storageManager;
    private final FileMetaStore metaStore;
    private final SysFileMapper sysFileMapper;
    private final FileManageService fileManageService;

    private LocalObjectStorage storage() {
        return storageManager.store();
    }

    /**
     * 按文件记录 ID 生成下载 URL：public 模式走公开直链，否则限时签名（S3 走预签名 GET）。
     */
    public FileDownloadUrlResp downloadUrl(String id, String source) {
        // 1. 解析 object_key（source=sys|biz）
        String objectKey = fileManageService.requireObjectKey(id, source);
        FileDownloadUrlResp resp = new FileDownloadUrlResp();
        // 1.1 S3：public 直链否则 presign GET
        if (storageManager.isS3()) {
            if (storageManager.settings().isPublicAccess()) {
                resp.setDownloadUrl(storageManager.settings().assemblePublicUrl(objectKey));
                resp.setExpiresAt("0");
                return resp;
            }
            long sec = storageManager.settings().getS3PresignExpireSeconds();
            if (sec <= 0) {
                sec = 900;
            }
            resp.setDownloadUrl(
                    storageManager.s3().presignGet(objectKey, java.time.Duration.ofSeconds(sec)));
            resp.setExpiresAt(String.valueOf(Instant.now().getEpochSecond() + sec));
            return resp;
        }
        // 2. public 模式：无签名直链；private：HMAC 签名 GET
        if (storageManager.settings().isPublicAccess()) {
            String publicUrl = storageManager.settings().assemblePublicUrl(objectKey);
            resp.setDownloadUrl(publicUrl);
            resp.setExpiresAt("0");
            return resp;
        }
        long expiresAt = Instant.now().getEpochSecond() + DOWNLOAD_URL_TTL_SECONDS;
        resp.setDownloadUrl(storage().signUrl("GET", objectKey, expiresAt));
        resp.setExpiresAt(String.valueOf(expiresAt));
        return resp;
    }

    /**
     * 签名下载：缺签 / 验签失败 → 403。
     */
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
            storage().verifySignature(method, key, expiresAt, sig);
        } catch (BizException ex) {
            throw BizException.forbidden(ex.getMessage());
        }
        return stream(key, attachment);
    }

    /**
     * 公开访问：全局 access_mode=public 才可匿名；private 模式一律 403。
     */
    public ResponseEntity<Resource> streamPublic(String key) {
        if (!storageManager.settings().isPublicAccess()) {
            throw BizException.forbidden("文件未公开");
        }
        return stream(key, false);
    }

    /**
     * 流式返回对象内容。
     *
     * @param attachment true 附件下载（application/octet-stream + attachment）；false 内联展示（按元信息
     *                   Content-Type）
     */
    public ResponseEntity<Resource> stream(String key, boolean attachment) {
        // S3 下载走预签名直链，服务端不提供字节流端点
        if (storageManager.isS3()) {
            throw BizException.of(404, "文件不存在");
        }
        // 1. 校验 key 非空并解析物理路径，对象缺失/为目录按 404 业务码返回
        if (StrUtil.isBlank(key)) {
            throw BizException.badRequest("key 不能为空");
        }
        Path path = storage().resolveObject(key);
        if (!Files.isRegularFile(path)) {
            throw BizException.of(404, "文件不存在");
        }
        // 2. 依据下载语义决定内容类型与 Content-Disposition
        long size;
        try {
            size = Files.size(path);
        } catch (IOException ex) {
            log.error("读取文件大小失败, key={}", key, ex);
            throw BizException.system("读取文件失败");
        }
        MediaType contentType = attachment ? DEFAULT_CONTENT_TYPE : resolveContentType(key);
        ContentDisposition disposition =
                (attachment ? ContentDisposition.attachment() : ContentDisposition.inline())
                        .filename(resolveFilename(key), StandardCharsets.UTF_8)
                        .build();
        // 3. 以文件资源流式返回，避免整包载入内存
        return ResponseEntity.ok()
                .contentType(contentType)
                .contentLength(size)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(new FileSystemResource(path));
    }

    /**
     * 解析展示用 Content-Type：优先取完成上传时记录的元信息，非法值回落为二进制流。
     */
    private MediaType resolveContentType(String key) {
        // 1. 优先 sys_file；2. sidecar；3. 二进制流
        SysFile row =
                sysFileMapper.selectOne(
                        new LambdaQueryWrapper<SysFile>().eq(SysFile::getObjectKey, key).last("LIMIT 1"));
        String contentType = row != null ? row.getContentType() : null;
        if (StrUtil.isBlank(contentType)) {
            contentType = metaStore.find(key).map(FileMeta::getContentType).orElse(null);
        }
        if (StrUtil.isBlank(contentType)) {
            return DEFAULT_CONTENT_TYPE;
        }
        try {
            return MediaType.parseMediaType(contentType);
        } catch (Exception ex) {
            return DEFAULT_CONTENT_TYPE;
        }
    }

    /**
     * 解析展示文件名：优先 sys_file.original_name，否则取 key 最后一段。
     */
    private String resolveFilename(String key) {
        SysFile row =
                sysFileMapper.selectOne(
                        new LambdaQueryWrapper<SysFile>()
                                .select(SysFile::getOriginalName)
                                .eq(SysFile::getObjectKey, key)
                                .last("LIMIT 1"));
        if (row != null && StrUtil.isNotBlank(row.getOriginalName())) {
            return row.getOriginalName();
        }
        String name = StrUtil.subAfter(key, '/', true);
        return StrUtil.isBlank(name) ? "file" : name;
    }
}
