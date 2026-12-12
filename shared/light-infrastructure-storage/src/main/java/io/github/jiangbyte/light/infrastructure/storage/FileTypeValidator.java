package io.github.jiangbyte.light.infrastructure.storage;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.types.exception.BizException;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 上传文件类型校验（对齐 gozero storage.ValidateUploadFileType）。
 */
public final class FileTypeValidator {

    private static final Set<String> DENIED_CONTENT_TYPES =
            Set.of(
                    "text/html",
                    "application/xhtml+xml",
                    "application/javascript",
                    "text/javascript",
                    "application/x-javascript",
                    "image/svg+xml");

    private static final Set<String> DENIED_EXTS =
            Set.of("html", "htm", "shtml", "xhtml", "js", "mjs", "cjs", "svg", "svgz");

    /**
     * 头像允许的位图扩展名（对齐 gozero IsAvatarImageExt）。
     */
    private static final Set<String> AVATAR_EXTS = Set.of("jpg", "jpeg", "png", "gif", "webp", "bmp");

    /**
     * 头像允许的安全 Content-Type（对齐 gozero IsSafeAvatarContentType）。
     */
    private static final Set<String> AVATAR_CONTENT_TYPES =
            Set.of("image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp", "image/bmp");

    private FileTypeValidator() {
    }

    /**
     * 头像上传额外限制为位图扩展名（禁 SVG/HTML 等）。
     */
    public static void validateAvatarUpload(String originalName, String contentType) {
        String ext = extOfFilename(originalName);
        if (!AVATAR_EXTS.contains(ext)) {
            throw BizException.badRequest("头像仅支持 jpg/png/gif/webp/bmp");
        }
        String ct = normalizeContentType(contentType);
        if (StrUtil.isNotBlank(ct) && !AVATAR_CONTENT_TYPES.contains(ct)) {
            throw BizException.badRequest("头像 Content-Type 须为图片类型");
        }
    }

    /**
     * 解析可安全 inline 的头像 Content-Type；非法时抛 404 口径（防探测）。
     *
     * @return 规范化 MIME（image/jpg → image/jpeg）
     */
    public static String resolveAvatarContentType(String storedCT, String originalName) {
        String ext = extOfFilename(originalName);
        if (!AVATAR_EXTS.contains(ext)) {
            throw BizException.of(404, "头像不存在");
        }
        String ct = normalizeContentType(storedCT);
        if (StrUtil.isBlank(ct)) {
            return contentTypeFromImageExt(ext);
        }
        if (!AVATAR_CONTENT_TYPES.contains(ct)) {
            throw BizException.of(404, "头像不存在");
        }
        return "image/jpg".equals(ct) ? "image/jpeg" : ct;
    }

    /**
     * 校验原始文件名与 Content-Type。
     */
    public static void validateUpload(String originalName, String contentType, String allowedCfg) {
        // 1. Content-Type 必填且非危险 MIME
        String ct = StrUtil.blankToDefault(contentType, "").trim().toLowerCase(Locale.ROOT);
        int semi = ct.indexOf(';');
        if (semi >= 0) {
            ct = ct.substring(0, semi).trim();
        }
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
        ParsedAllow allow = parseAllowed(allowedCfg);
        if (!allow.allowAll && !allow.set.contains(ext)) {
            throw BizException.badRequest("不允许上传该文件类型");
        }
    }

    /**
     * 取清洗后的扩展名（小写、无点）。
     */
    public static String extOfFilename(String name) {
        return extOfFilename0(name);
    }

    /**
     * 校验存储配置项 storage.allowed_extensions 的取值（对齐 gozero ValidateAllowedExtensionsConfig）。
     *
     * <p>禁止空值、禁止用 {@code *} 放开全部扩展名，扩展名只能是字母/数字且不超过 16 字符。
     */
    public static void validateAllowedExtensionsConfig(String raw) {
        // 1. 空值直接拒绝（与 Go 一致：不回落默认，要求显式配置）
        String text = StrUtil.trimToEmpty(raw);
        if (StrUtil.isBlank(text)) {
            throw BizException.badRequest("允许的文件类型不能为空");
        }
        // 2. 解析并拒绝 * 放开全部
        ParsedAllow allow = parseAllowed(text);
        if (allow.allowAll) {
            throw BizException.badRequest("不允许使用 * 放开全部扩展名");
        }
        if (allow.set.isEmpty()) {
            throw BizException.badRequest("允许的文件类型无效");
        }
        // 3. 逐项校验字符集与长度
        for (String ext : allow.set) {
            for (int i = 0; i < ext.length(); i++) {
                char c = ext.charAt(i);
                if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9'))) {
                    throw BizException.badRequest("扩展名仅允许字母与数字：" + ext);
                }
            }
            if (ext.length() > 16) {
                throw BizException.badRequest("扩展名过长：" + ext);
            }
        }
    }

    /**
     * 取清洗后的扩展名（内部实现，供 extOfFilename 与校验复用）。
     */
    private static String extOfFilename0(String name) {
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
        String text = StrUtil.blankToDefault(raw, StorageKeys.DEFAULT_ALLOWED_EXTENSIONS).trim();
        if (StrUtil.isBlank(text)) {
            text = StorageKeys.DEFAULT_ALLOWED_EXTENSIONS;
        }
        Set<String> set = new HashSet<>();
        for (String part : text.split("[,;\\s]+")) {
            String ext = normalizeExt(part);
            if (ext.isEmpty()) {
                continue;
            }
            if ("*".equals(ext)) {
                return new ParsedAllow(true, Set.of());
            }
            set.add(ext);
        }
        if (set.isEmpty()) {
            set =
                    Arrays.stream(StorageKeys.DEFAULT_ALLOWED_EXTENSIONS.split(","))
                            .map(FileTypeValidator::normalizeExt)
                            .filter(StrUtil::isNotBlank)
                            .collect(Collectors.toSet());
        }
        return new ParsedAllow(false, set);
    }

    private static String normalizeExt(String s) {
        String ext = StrUtil.blankToDefault(s, "").trim().toLowerCase(Locale.ROOT);
        if (ext.startsWith(".")) {
            ext = ext.substring(1);
        }
        return ext;
    }

    private static String normalizeContentType(String contentType) {
        String ct = StrUtil.blankToDefault(contentType, "").trim().toLowerCase(Locale.ROOT);
        int semi = ct.indexOf(';');
        if (semi >= 0) {
            ct = ct.substring(0, semi).trim();
        }
        return ct;
    }

    private static String contentTypeFromImageExt(String ext) {
        return switch (ext) {
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "gif" -> "image/gif";
            case "webp" -> "image/webp";
            case "bmp" -> "image/bmp";
            default -> "application/octet-stream";
        };
    }

    private record ParsedAllow(boolean allowAll, Set<String> set) {
    }
}
