package io.github.jiangbyte.light.infrastructure.storage;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import io.github.jiangbyte.light.types.exception.BizException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * 本地内容寻址对象存储，提供 HMAC 签名 URL（S3 对等形态）。
 */
@Slf4j
public class LocalObjectStorage {

    /**
     * 未完成分片会话目录前缀（对齐 gozero uploadsDir）
     */
    public static final String UPLOADS_DIR = ".uploads";

    /**
     * 会话描述文件名
     */
    private static final String SESSION_FILE = "session.json";

    /**
     * 已完成状态（与 UploadSession / DB 枚举一致；完成会话不应被 GC）
     */
    private static final int STATUS_COMPLETED = 1;

    private static final Pattern EXPIRE_AT_RE = Pattern.compile("\"expireAt\"\\s*:\\s*(\\d+)");
    private static final Pattern CREATED_AT_RE = Pattern.compile("\"createdAt\"\\s*:\\s*(\\d+)");
    private static final Pattern STATUS_RE = Pattern.compile("\"status\"\\s*:\\s*(\\d+)");

    @Getter
    private final Path root;
    private final String signSecret;

    /**
     * API 前缀，签名相对路径用（对齐 gozero Local.APIPrefix）
     */
    private final String apiPrefix;

    public LocalObjectStorage(String rootDir, String signSecret) {
        this(rootDir, signSecret, "/api/v1");
    }

    public LocalObjectStorage(String rootDir, String signSecret, String apiPrefix) {
        this.root = Path.of(rootDir).toAbsolutePath().normalize();
        this.signSecret = StrUtil.blankToDefault(signSecret, "");
        String prefix = StrUtil.blankToDefault(apiPrefix, "/api/v1").trim();
        if (!prefix.startsWith("/")) {
            prefix = "/" + prefix;
        }
        this.apiPrefix = StrUtil.removeSuffix(prefix, "/");
        FileUtil.mkdir(this.root.toFile());
    }

    public String objectPath(String objectKey) {
        String key = objectKey.replace("\\", "/");
        if (key.contains("..")) {
            throw BizException.badRequest("object_key 无效");
        }
        return key;
    }

    public Path resolveObject(String objectKey) {
        String key = objectPath(objectKey);
        Path path = root.resolve(key).normalize();
        if (!path.startsWith(root)) {
            throw BizException.badRequest("object_key 无效");
        }
        return path;
    }

    public String contentAddressKey(byte[] content) {
        String sha = DigestUtil.sha256Hex(content);
        return sha.substring(0, 2) + "/" + sha + ".bin";
    }

    public void putBytes(String objectKey, byte[] content) {
        Path path = resolveObject(objectKey);
        FileUtil.mkParentDirs(path.toFile());
        FileUtil.writeBytes(content, path.toFile());
    }

    public byte[] getBytes(String objectKey) {
        Path path = resolveObject(objectKey);
        if (!Files.exists(path)) {
            throw BizException.badRequest("文件不存在");
        }
        return FileUtil.readBytes(path.toFile());
    }

    public void putStream(String objectKey, InputStream in) throws IOException {
        Path path = resolveObject(objectKey);
        FileUtil.mkParentDirs(path.toFile());
        Files.copy(in, path);
    }

    public boolean exists(String objectKey) {
        return Files.exists(resolveObject(objectKey));
    }

    public long size(String objectKey) {
        Path path = resolveObject(objectKey);
        if (!Files.exists(path)) {
            return 0L;
        }
        return FileUtil.size(path.toFile());
    }

    /**
     * 生成带签名的上传/下载相对 URL（对齐 gozero SignLocalURL：path?query，无绝对基址）。
     */
    public String signUrl(String method, String objectKey, long expiresAtEpochSec) {
        String sig = sign(method, objectKey, expiresAtEpochSec);
        return apiPrefix
                + "/file/signed?key="
                + urlEncode(objectKey)
                + "&expires="
                + expiresAtEpochSec
                + "&method="
                + method.toUpperCase(Locale.ROOT)
                + "&sig="
                + sig;
    }

    public void verifySignature(String method, String objectKey, long expiresAtEpochSec, String sig) {
        if (Instant.now().getEpochSecond() > expiresAtEpochSec) {
            throw BizException.forbidden("签名已过期");
        }
        String expect = sign(method, objectKey, expiresAtEpochSec);
        if (!expect.equalsIgnoreCase(StrUtil.blankToDefault(sig, ""))) {
            throw BizException.forbidden("签名无效");
        }
    }

    /**
     * 清理过期未完成分片目录（对齐 gozero localStore.GCExpired）。
     *
     * <p>判定：session.json 的 expireAt；缺省则用 createdAt + uploadExpireSeconds；status=已完成跳过。
     *
     * @return 成功删除的会话目录数
     */
    public int gcExpired(long nowEpochSec, long uploadExpireSeconds) {
        // 1. 定位 .uploads；目录不存在视为无待清理项
        Path uploads = root.resolve(UPLOADS_DIR).normalize();
        if (!uploads.startsWith(root) || !Files.isDirectory(uploads)) {
            return 0;
        }
        long expireSec =
                uploadExpireSeconds > 0
                        ? uploadExpireSeconds
                        : StorageSettings.DEFAULT_UPLOAD_EXPIRE_SECONDS;
        int removed = 0;
        // 2. 逐目录读 session.json，过期且未完成则整目录删除
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(uploads)) {
            for (Path dir : stream) {
                if (!Files.isDirectory(dir)) {
                    continue;
                }
                if (!shouldGcUploadDir(dir, nowEpochSec, expireSec)) {
                    continue;
                }
                try {
                    FileUtil.del(dir.toFile());
                    removed++;
                } catch (Exception ex) {
                    log.warn("storage GCExpired 删除失败, dir={}, err={}", dir.getFileName(), ex.getMessage());
                }
            }
        } catch (IOException ex) {
            log.warn("storage GCExpired 列举失败, err={}", ex.getMessage());
        }
        return removed;
    }

    /**
     * 判断上传会话目录是否应被 GC：过期且非已完成。
     */
    private boolean shouldGcUploadDir(Path dir, long nowEpochSec, long uploadExpireSeconds) {
        Path meta = dir.resolve(SESSION_FILE);
        if (!Files.isRegularFile(meta)) {
            // 无会话描述的残留目录：按目录 mtime 粗判，避免误删刚创建目录
            try {
                long mtime = Files.getLastModifiedTime(dir).toInstant().getEpochSecond();
                return nowEpochSec > mtime + uploadExpireSeconds;
            } catch (IOException ex) {
                return false;
            }
        }
        String json;
        try {
            json = Files.readString(meta, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            return false;
        }
        // status=1（已完成）保留，与 gozero meta.Status != completed 一致
        long status = readJsonLong(json, STATUS_RE);
        if (status == STATUS_COMPLETED) {
            return false;
        }
        long expireAt = readJsonLong(json, EXPIRE_AT_RE);
        if (expireAt <= 0) {
            long createdAt = readJsonLong(json, CREATED_AT_RE);
            if (createdAt <= 0) {
                return false;
            }
            expireAt = createdAt + uploadExpireSeconds;
        }
        return nowEpochSec > expireAt;
    }

    private static long readJsonLong(String json, Pattern pattern) {
        Matcher m = pattern.matcher(json);
        if (!m.find()) {
            return 0L;
        }
        try {
            return Long.parseLong(m.group(1));
        } catch (NumberFormatException ex) {
            return 0L;
        }
    }

    private String sign(String method, String objectKey, long expiresAtEpochSec) {
        String payload =
                method.toUpperCase(Locale.ROOT) + "\n" + objectPath(objectKey) + "\n" + expiresAtEpochSec;
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(signSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexUtil.encodeHexStr(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw BizException.system("签名失败");
        }
    }

    private static String urlEncode(String value) {
        return java.net.URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
