package io.github.jiangbyte.light.infrastructure.storage;

import cn.hutool.core.util.StrUtil;
import lombok.Builder;
import lombok.Value;

/**
 * 运行时存储配置快照（来自 sys_config，可热更新）。
 */
@Value
@Builder
public class StorageSettings {

    /**
     * 默认分片大小 8MiB
     */
    public static final long DEFAULT_CHUNK_SIZE = 8L * 1024 * 1024;

    /**
     * 默认单对象上限 32GiB
     */
    public static final long DEFAULT_MAX_OBJECT_BYTES = 32L * 1024 * 1024 * 1024;

    /**
     * max_parts 上限
     */
    public static final int DEFAULT_MAX_PARTS_CAP = 10000;

    /**
     * 默认上传会话过期（秒）
     */
    public static final long DEFAULT_UPLOAD_EXPIRE_SECONDS = 86400;

    String provider;
    String accessMode;
    String publicBaseUrl;
    long chunkSizeBytes;
    long maxObjectBytes;
    long uploadExpireSeconds;
    boolean fullContentHash;
    String localRoot;
    String allowedExtensions;

    /**
     * 进程注入：HMAC 签名密钥（对齐 gozero = PwdCipher.PrivateKey）
     */
    String signSecret;

    /**
     * 进程注入：API 前缀，如 /api/v1（对齐 gozero Local.APIPrefix）
     */
    String apiPrefix;

    /**
     * 进程注入：允许 http 的 PublicBaseURL（本地调试）
     */
    boolean allowInsecurePublicUrl;

    /**
     * S3 兼容后端配置。
     */
    String s3Endpoint;

    String s3Region;
    String s3Bucket;
    String s3AccessKey;
    String s3SecretKey;
    boolean s3ForcePathStyle;
    long s3PresignExpireSeconds;

    /**
     * 是否使用 S3 后端。
     */
    public boolean isS3() {
        return StorageKeys.PROVIDER_S3.equalsIgnoreCase(StrUtil.blankToDefault(provider, "local"));
    }

    /**
     * 由 chunk_size + max_object 推导 max_parts，上限 10000。
     */
    public int maxParts() {
        long chunk = chunkSizeBytes > 0 ? chunkSizeBytes : DEFAULT_CHUNK_SIZE;
        long maxObj = maxObjectBytes > 0 ? maxObjectBytes : DEFAULT_MAX_OBJECT_BYTES;
        long parts = (maxObj + chunk - 1) / chunk;
        if (parts < 1) {
            parts = 1;
        }
        return (int) Math.min(parts, DEFAULT_MAX_PARTS_CAP);
    }

    /**
     * 指纹：配置变更时用于懒重建 Store。
     */
    public String fingerprint() {
        return String.join(
                "|",
                StrUtil.blankToDefault(provider, ""),
                StrUtil.blankToDefault(accessMode, ""),
                StrUtil.blankToDefault(publicBaseUrl, ""),
                String.valueOf(chunkSizeBytes),
                String.valueOf(maxObjectBytes),
                String.valueOf(uploadExpireSeconds),
                String.valueOf(fullContentHash),
                StrUtil.blankToDefault(localRoot, ""),
                StrUtil.blankToDefault(apiPrefix, ""),
                String.valueOf(allowInsecurePublicUrl),
                String.valueOf(StrUtil.length(signSecret)),
                StrUtil.blankToDefault(allowedExtensions, ""),
                StrUtil.blankToDefault(s3Endpoint, ""),
                StrUtil.blankToDefault(s3Region, ""),
                StrUtil.blankToDefault(s3Bucket, ""),
                StrUtil.blankToDefault(s3AccessKey, ""),
                String.valueOf(StrUtil.length(s3SecretKey)),
                String.valueOf(s3ForcePathStyle),
                String.valueOf(s3PresignExpireSeconds));
    }

    /**
     * 公开读 URL；access_mode 非 public 时返回空串（与 gozero AssemblePublicURL 一致）。
     */
    public String assemblePublicUrl(String objectKey) {
        if (!isPublicAccess() || StrUtil.isBlank(publicBaseUrl)) {
            return "";
        }
        String base = StrUtil.removeSuffix(publicBaseUrl, "/");
        // S3 公开直链：base/{pathEscape(key)}（对齐 gozero BuildS3PublicURL）；local 走内部 public 端点
        if (isS3()) {
            return base + "/" + pathEscapeKey(StrUtil.blankToDefault(objectKey, ""));
        }
        return base
                + "/api/v1/file/public?key="
                + java.net.URLEncoder.encode(
                StrUtil.blankToDefault(objectKey, ""), java.nio.charset.StandardCharsets.UTF_8);
    }

    /**
     * 按路径段转义对象键（空格编码为 %20，而非 +）。
     */
    private static String pathEscapeKey(String key) {
        StringBuilder sb = new StringBuilder();
        String[] parts = key.split("/", -1);
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                sb.append('/');
            }
            sb.append(
                    java.net.URLEncoder.encode(parts[i], java.nio.charset.StandardCharsets.UTF_8)
                            .replace("+", "%20"));
        }
        return sb.toString();
    }

    public boolean isPublicAccess() {
        return "public".equalsIgnoreCase(StrUtil.blankToDefault(accessMode, "private"));
    }
}
