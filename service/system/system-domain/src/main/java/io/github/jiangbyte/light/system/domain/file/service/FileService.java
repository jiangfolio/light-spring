package io.github.jiangbyte.light.system.domain.file.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.domain.file.model.UploadSession;
import io.github.jiangbyte.light.system.domain.file.model.entity.SysFileUploadEntity;
import io.github.jiangbyte.light.types.exception.BizException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

/**
 * 文件领域服务实现：上传类型/大小/分片与上传会话生命周期规则。
 *
 * <p>不直接接触 DB 与对象存储，配置值（允许扩展名、分片大小等）由应用层快照传入。
 */
@Service
public class FileService implements IFileService {

    /**
     * storage.allowed_extensions 缺省白名单（与 shared storage StorageKeys 保持一致）。
     */
    private static final String DEFAULT_ALLOWED_EXTENSIONS =
            "jpg,jpeg,png,gif,webp,bmp,pdf,txt,csv,doc,docx,xls,xlsx,ppt,pptx,zip,7z,mp3,mp4";

    /**
     * 危险 MIME：可执行脚本 / 可内联渲染的文档类型。
     */
    private static final Set<String> DENIED_CONTENT_TYPES =
            Set.of(
                    "text/html",
                    "application/xhtml+xml",
                    "application/javascript",
                    "text/javascript",
                    "application/x-javascript",
                    "image/svg+xml");

    /**
     * 危险扩展名。
     */
    private static final Set<String> DENIED_EXTS =
            Set.of("html", "htm", "shtml", "xhtml", "js", "mjs", "cjs", "svg", "svgz");

    /**
     * 业务类型合法形态（用于 object_key 分级，防路径注入）。
     */
    private static final java.util.regex.Pattern BIZ_TYPE_RE =
            java.util.regex.Pattern.compile("^[a-zA-Z0-9_-]{1,64}$");

    private static final String DEFAULT_BIZ_TYPE = "sys";
    private static final int MAX_ORIGINAL_NAME = 255;
    private static final int MAX_CONTENT_TYPE = 128;

    @Override
    public void validateOriginalName(String originalName) {
        if (StrUtil.isBlank(originalName)) {
            throw BizException.badRequest("original_name 不能为空");
        }
        if (originalName.length() > MAX_ORIGINAL_NAME) {
            throw BizException.badRequest("original_name 过长");
        }
    }

    @Override
    public void validateContentType(String contentType) {
        if (contentType != null && contentType.length() > MAX_CONTENT_TYPE) {
            throw BizException.badRequest("content_type 过长");
        }
    }

    @Override
    public void validateAllowedType(
            String originalName, String contentType, String allowedExtensions) {
        // 1. Content-Type 必填且非危险 MIME
        String ct = normalizeContentType(contentType);
        if (StrUtil.isBlank(ct)) {
            throw BizException.badRequest("缺少 Content-Type");
        }
        if (DENIED_CONTENT_TYPES.contains(ct)) {
            throw BizException.badRequest("不允许的文件 Content-Type");
        }
        // 2. 扩展名：危险一律拒绝；其余走白名单（* 仍拦危险扩展名）
        String ext = extOfFilename(originalName);
        if (StrUtil.isBlank(ext)) {
            throw BizException.badRequest("文件缺少扩展名");
        }
        if (DENIED_EXTS.contains(ext)) {
            throw BizException.badRequest("不允许上传该文件类型");
        }
        ParsedAllow allow = parseAllowed(allowedExtensions);
        if (!allow.allowAll && !allow.extensions.contains(ext)) {
            throw BizException.badRequest("不允许上传该文件类型");
        }
    }

    @Override
    public String normalizeBizType(String bizType) {
        String value = StrUtil.trimToEmpty(bizType);
        if (StrUtil.isBlank(value)) {
            value = DEFAULT_BIZ_TYPE;
        }
        if (!BIZ_TYPE_RE.matcher(value).matches()) {
            throw BizException.badRequest("biz_type 无效");
        }
        return value;
    }

    @Override
    public long parseBizId(Long bizId) {
        return bizId == null ? 0L : bizId;
    }

    @Override
    public String requireKey(String key) {
        // 1. 非空校验
        if (StrUtil.isBlank(key)) {
            throw BizException.badRequest("object_key 不能为空");
        }
        // 2. 首段以 . 开头的 key 保留给内部目录（.uploads），避免与业务对象混淆
        if (key.startsWith(".")) {
            throw BizException.badRequest("object_key 不能使用保留前缀");
        }
        // 3. 路径穿越在入口即拒绝（存储层 resolveObject 亦有兜底）
        if (key.contains("..")) {
            throw BizException.badRequest("object_key 非法");
        }
        return key;
    }

    @Override
    public String requireUploadId(String uploadId) {
        if (StrUtil.isBlank(uploadId)) {
            throw BizException.badRequest("upload_id 不能为空");
        }
        return uploadId;
    }

    @Override
    public long parsePartNumber(Long partNumber, long maxParts) {
        if (partNumber == null) {
            throw BizException.badRequest("part_number 无效");
        }
        return parsePartNumber(String.valueOf(partNumber), maxParts);
    }

    @Override
    public long parsePartNumber(String partNumber, long maxParts) {
        long number = parseLong(partNumber, "part_number");
        if (number < 1 || number > maxParts) {
            throw BizException.badRequest("part_number 超出范围");
        }
        return number;
    }

    @Override
    public void requirePartBody(byte[] body) {
        if (body == null || body.length == 0) {
            throw BizException.badRequest("分片内容不能为空");
        }
    }

    @Override
    public void validatePartSize(byte[] body, long chunkSize) {
        if (body != null && body.length > chunkSize) {
            throw BizException.badRequest("分片超过 chunk_size 上限");
        }
    }

    @Override
    public void validateOptionalPartClaim(String size, String chunkSha256, long chunkSizeLimit) {
        // 1. size 声明必须为正数且不超过 chunk_size
        if (StrUtil.isNotBlank(size)) {
            long value = parseLong(size, "size");
            if (value <= 0 || value > chunkSizeLimit) {
                throw BizException.badRequest("size 超出分片大小限制");
            }
        }
        // 2. chunk_sha256 声明必须为 64 位十六进制
        if (StrUtil.isNotBlank(chunkSha256) && !chunkSha256.matches("[0-9a-fA-F]{64}")) {
            throw BizException.badRequest("chunk_sha256 格式无效");
        }
    }

    @Override
    public UploadSession assertActiveSession(UploadSession session, String objectKey) {
        if (!session.getKey().equals(objectKey)) {
            throw BizException.badRequest("object_key 与上传会话不一致");
        }
        // 过期会话拒绝继续分片/合并（对齐 gozero ExpireAt 校验）
        if (session.getExpireAt() > 0 && Instant.now().getEpochSecond() > session.getExpireAt()) {
            throw BizException.badRequest("上传会话已过期");
        }
        return session;
    }

    @Override
    public UploadSession assertOwnedSession(UploadSession session, String objectKey, long userId) {
        assertActiveSession(session, objectKey);
        if (session.getUserId() != userId) {
            throw BizException.forbidden("无权操作该上传会话");
        }
        return session;
    }

    @Override
    public void assertUploading(Integer status) {
        if (status == null || status != SysFileUploadEntity.STATUS_UPLOADING) {
            throw BizException.of(409, "上传会话状态不允许此操作");
        }
    }

    @Override
    public void assertNotExpired(LocalDateTime expireAt) {
        if (expireAt != null && expireAt.isBefore(LocalDateTime.now())) {
            throw BizException.of(410, "上传会话已过期");
        }
    }

    @Override
    public void assertMerkleMatches(String declared, String computed) {
        if (StrUtil.isNotBlank(declared) && !declared.equalsIgnoreCase(computed)) {
            throw BizException.badRequest("merkle_sha256 校验不一致");
        }
    }

    private long parseLong(String value, String field) {
        if (StrUtil.isBlank(value)) {
            throw BizException.badRequest(field + " 不能为空");
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException ex) {
            throw BizException.badRequest(field + " 无效");
        }
    }

    private static String normalizeContentType(String contentType) {
        String ct = StrUtil.blankToDefault(contentType, "").trim().toLowerCase(Locale.ROOT);
        int semi = ct.indexOf(';');
        if (semi >= 0) {
            ct = ct.substring(0, semi).trim();
        }
        return ct;
    }

    private static String extOfFilename(String name) {
        String base = StrUtil.blankToDefault(name, "").trim();
        int slash = Math.max(base.lastIndexOf('/'), base.lastIndexOf('\\'));
        if (slash >= 0) {
            base = base.substring(slash + 1);
        }
        int dot = base.lastIndexOf('.');
        if (dot < 0 || dot == base.length() - 1) {
            return "";
        }
        return normalizeExt(base.substring(dot + 1));
    }

    private static ParsedAllow parseAllowed(String raw) {
        String text = StrUtil.blankToDefault(raw, DEFAULT_ALLOWED_EXTENSIONS).trim();
        if (StrUtil.isBlank(text)) {
            text = DEFAULT_ALLOWED_EXTENSIONS;
        }
        Set<String> extensions = new HashSet<>();
        for (String part : text.split("[,;\\s]+")) {
            String ext = normalizeExt(part);
            if (ext.isEmpty()) {
                continue;
            }
            if ("*".equals(ext)) {
                return new ParsedAllow(true, Set.of());
            }
            extensions.add(ext);
        }
        if (extensions.isEmpty()) {
            extensions =
                    Arrays.stream(DEFAULT_ALLOWED_EXTENSIONS.split(","))
                            .map(FileService::normalizeExt)
                            .filter(StrUtil::isNotBlank)
                            .collect(Collectors.toSet());
        }
        return new ParsedAllow(false, extensions);
    }

    private static String normalizeExt(String value) {
        String ext = StrUtil.blankToDefault(value, "").trim().toLowerCase(Locale.ROOT);
        if (ext.startsWith(".")) {
            ext = ext.substring(1);
        }
        return ext;
    }

    private record ParsedAllow(boolean allowAll, Set<String> extensions) {
    }
}
