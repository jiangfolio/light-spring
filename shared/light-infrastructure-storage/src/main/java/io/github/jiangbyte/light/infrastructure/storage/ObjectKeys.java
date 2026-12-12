package io.github.jiangbyte.light.infrastructure.storage;

import io.github.jiangbyte.light.types.exception.BizException;

import java.security.SecureRandom;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;

/**
 * object_key 生成与原始文件名清洗（对齐 gozero storage/object_key.go）。
 */
public final class ObjectKeys {

    /**
     * 文件名 unsafe 字符（仅保留字母数字与 ._-，其余折叠为 _）。
     */
    private static final Pattern UNSAFE_NAME_CHARS = Pattern.compile("[^a-zA-Z0-9._-]+");

    /**
     * 原始文件名最大字符数。
     */
    private static final int MAX_ORIGINAL_CHARS = 200;

    private static final DateTimeFormatter YEAR = DateTimeFormatter.ofPattern("yyyy");

    private static final SecureRandom RANDOM = new SecureRandom();

    private ObjectKeys() {
    }

    /**
     * 清洗原始文件名，仅保留 key 白名单字符并保留扩展名（对齐 gozero SanitizeOriginalName）。
     */
    public static String sanitizeOriginalName(String name) {
        String base = name == null ? "" : name.trim();
        int slash = Math.max(base.lastIndexOf('/'), base.lastIndexOf('\\'));
        if (slash >= 0) {
            base = base.substring(slash + 1);
        }
        if (base.isEmpty() || ".".equals(base) || "..".equals(base)) {
            throw BizException.badRequest("原始文件名无效");
        }
        if (base.codePointCount(0, base.length()) > MAX_ORIGINAL_CHARS) {
            throw BizException.badRequest("原始文件名过长");
        }
        String safe = UNSAFE_NAME_CHARS.matcher(base).replaceAll("_");
        // 保留扩展名：只清洗主干
        String ext = "";
        String stem = safe;
        int dot = safe.lastIndexOf('.');
        if (dot >= 0) {
            ext = safe.substring(dot);
            stem = safe.substring(0, dot);
        }
        stem = trimChars(stem, "._-");
        if (stem.isEmpty()) {
            stem = "file";
        }
        return stem + ext;
    }

    /**
     * 生成服务端 object_key：{prefix}/{userId}/{yyyy}/{randHex}_{safeName}（对齐 gozero BuildObjectKey）。
     */
    public static String buildObjectKey(String prefix, long userId, String originalName) {
        String safe = sanitizeOriginalName(originalName);
        byte[] buf = new byte[8];
        RANDOM.nextBytes(buf);
        String rand = hex(buf);
        String year = ZonedDateTime.now(ZoneOffset.UTC).format(YEAR);
        return prefix + "/" + userId + "/" + year + "/" + rand + "_" + safe;
    }

    /**
     * 规范化 object_key（对齐 gozero storage.NormalizeKey）：trim、长度≤512、字符集 [A-Za-z0-9._/-]，禁止绝对路径/反斜杠/控制字符，
     * 禁止空段与 . / .. 段。
     */
    public static String normalizeObjectKey(String raw) {
        String key = raw == null ? "" : raw.trim();
        if (key.isEmpty() || key.length() > 512) {
            throw BizException.badRequest("object_key 无效");
        }
        if (!key.matches("^[A-Za-z0-9._/-]+$")) {
            throw BizException.badRequest("object_key 无效");
        }
        if (key.startsWith("/") || key.contains("\\")) {
            throw BizException.badRequest("object_key 无效");
        }
        for (String seg : key.split("/", -1)) {
            if (seg.isEmpty() || ".".equals(seg) || "..".equals(seg)) {
                throw BizException.badRequest("object_key 无效");
            }
        }
        return key;
    }

    private static String trimChars(String s, String chars) {
        int start = 0;
        int end = s.length();
        while (start < end && chars.indexOf(s.charAt(start)) >= 0) {
            start++;
        }
        while (end > start && chars.indexOf(s.charAt(end - 1)) >= 0) {
            end--;
        }
        return s.substring(start, end);
    }

    private static String hex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
