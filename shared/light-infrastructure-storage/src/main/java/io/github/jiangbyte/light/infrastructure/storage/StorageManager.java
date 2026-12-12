package io.github.jiangbyte.light.infrastructure.storage;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.types.exception.BizException;

import java.net.URI;
import java.util.concurrent.atomic.AtomicReference;

import lombok.extern.slf4j.Slf4j;

/**
 * 按 sys_config 指纹懒重建存储后端；配置热更新后无需重启。 支持 local（本地盘 + HMAC 预签名）与 s3（S3/MinIO 直传预签名）两种 provider。
 */
@Slf4j
public class StorageManager {

    private final StorageConfigSource configSource;
    private final String signSecret;
    private final String apiPrefix;

    /**
     * 本地调试：允许 http 的 PublicBaseURL（对齐 gozero）
     */
    private final boolean allowInsecurePublicUrl;

    private final AtomicReference<Holder> current = new AtomicReference<>();

    public StorageManager(
            StorageConfigSource configSource,
            String signSecret,
            String apiPrefix,
            boolean allowInsecurePublicUrl) {
        this.configSource = configSource;
        this.signSecret = StrUtil.blankToDefault(signSecret, "");
        this.apiPrefix = StrUtil.blankToDefault(apiPrefix, "/api/v1");
        this.allowInsecurePublicUrl = allowInsecurePublicUrl;
    }

    /**
     * 当前运行时配置快照（含推导的 max_parts 与 provider 专用字段）。
     */
    public StorageSettings settings() {
        return ensure().settings;
    }

    /**
     * 是否 S3 后端。
     */
    public boolean isS3() {
        return ensure().settings.isS3();
    }

    /**
     * 本地存储（仅 provider=local 时可用）。
     */
    public LocalObjectStorage store() {
        Holder holder = ensure();
        if (holder.store == null) {
            throw BizException.system("当前为 S3 存储，不支持本地对象路径操作");
        }
        return holder.store;
    }

    /**
     * S3 存储（仅 provider=s3 时可用）。
     */
    public S3ObjectStorage s3() {
        Holder holder = ensure();
        if (holder.s3 == null) {
            throw BizException.system("当前为本地存储，不支持 S3 操作");
        }
        return holder.s3;
    }

    /**
     * 清理过期未完成分片（local: 磁盘会话目录；s3: 未完成 multipart）。
     */
    public int gcExpired() {
        Holder holder = ensure();
        long now = java.time.Instant.now().getEpochSecond();
        if (holder.s3 != null) {
            return holder.s3.gcExpired(now);
        }
        long expireSec = holder.settings.getUploadExpireSeconds();
        return holder.store.gcExpired(now, expireSec);
    }

    /**
     * 从配置源组装 Settings（每次 Get 都会读配置，缓存命中由 AppConfig 代际层负责）。
     */
    public StorageSettings resolveSettings() {
        // 1. 读 storage.* 键（缺省与 gozero / SQL seed 一致）
        String provider = configSource.getString(StorageKeys.PROVIDER, StorageKeys.DEFAULT_PROVIDER);
        String accessMode =
                configSource.getString(StorageKeys.ACCESS_MODE, StorageKeys.DEFAULT_ACCESS_MODE);
        String publicBaseUrl = configSource.getString(StorageKeys.PUBLIC_BASE_URL, "");
        long chunkSize =
                configSource.getLong(StorageKeys.CHUNK_SIZE_BYTES, StorageSettings.DEFAULT_CHUNK_SIZE);
        long maxObject =
                configSource.getLong(
                        StorageKeys.MAX_OBJECT_BYTES, StorageSettings.DEFAULT_MAX_OBJECT_BYTES);
        long uploadExpire =
                configSource.getLong(
                        StorageKeys.UPLOAD_EXPIRE_SECONDS, StorageSettings.DEFAULT_UPLOAD_EXPIRE_SECONDS);
        boolean fullHash = configSource.getBool(StorageKeys.FULL_CONTENT_HASH, false);
        String localRoot =
                configSource.getString(StorageKeys.LOCAL_ROOT, StorageKeys.DEFAULT_LOCAL_ROOT);
        if (StrUtil.isBlank(localRoot)) {
            localRoot = StorageKeys.DEFAULT_LOCAL_ROOT;
        }
        String allowed =
                configSource.getString(
                        StorageKeys.ALLOWED_EXTENSIONS, StorageKeys.DEFAULT_ALLOWED_EXTENSIONS);
        // 2. 公开读校验（对齐 gozero Validate）
        String mode = StrUtil.blankToDefault(accessMode, StorageKeys.DEFAULT_ACCESS_MODE);
        String pub = StrUtil.blankToDefault(publicBaseUrl, "");
        if ("public".equalsIgnoreCase(mode)) {
            pub = validatePublicBaseUrl(pub);
        }
        // 3. 组装不可变快照
        return StorageSettings.builder()
                .provider(StrUtil.blankToDefault(provider, StorageKeys.DEFAULT_PROVIDER))
                .accessMode(mode)
                .publicBaseUrl(pub)
                .chunkSizeBytes(chunkSize > 0 ? chunkSize : StorageSettings.DEFAULT_CHUNK_SIZE)
                .maxObjectBytes(maxObject > 0 ? maxObject : StorageSettings.DEFAULT_MAX_OBJECT_BYTES)
                .uploadExpireSeconds(
                        uploadExpire > 0 ? uploadExpire : StorageSettings.DEFAULT_UPLOAD_EXPIRE_SECONDS)
                .fullContentHash(fullHash)
                .localRoot(localRoot)
                .allowedExtensions(allowed)
                .signSecret(signSecret)
                .apiPrefix(apiPrefix)
                .allowInsecurePublicUrl(allowInsecurePublicUrl)
                .s3Endpoint(configSource.getString(StorageKeys.S3_ENDPOINT, ""))
                .s3Region(configSource.getString(StorageKeys.S3_REGION, StorageKeys.DEFAULT_S3_REGION))
                .s3Bucket(configSource.getString(StorageKeys.S3_BUCKET, ""))
                .s3AccessKey(configSource.getString(StorageKeys.S3_ACCESS_KEY, ""))
                .s3SecretKey(configSource.getString(StorageKeys.S3_SECRET_KEY, ""))
                .s3ForcePathStyle(configSource.getBool(StorageKeys.S3_FORCE_PATH_STYLE, true))
                .s3PresignExpireSeconds(
                        configSource.getLong(
                                StorageKeys.S3_PRESIGN_EXPIRE_SECONDS,
                                StorageKeys.DEFAULT_S3_PRESIGN_EXPIRE_SECONDS))
                .build();
    }

    private String validatePublicBaseUrl(String base) {
        if (StrUtil.isBlank(base)) {
            throw BizException.system("AccessMode=public 时必须配置 storage.public_base_url");
        }
        try {
            URI u = URI.create(base.trim());
            if (StrUtil.isBlank(u.getScheme()) || StrUtil.isBlank(u.getHost())) {
                throw BizException.system("storage.public_base_url 无效");
            }
            if (!"https".equalsIgnoreCase(u.getScheme()) && !allowInsecurePublicUrl) {
                throw BizException.system(
                        "storage.public_base_url 必须为 https（本地调试可开 allow-insecure-public-url）");
            }
            return StrUtil.removeSuffix(base.trim(), "/");
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            throw BizException.system("storage.public_base_url 无效");
        }
    }

    private Holder ensure() {
        StorageSettings settings = resolveSettings();
        String fp = settings.fingerprint();
        Holder hit = current.get();
        if (hit != null && fp.equals(hit.fingerprint)) {
            return hit;
        }
        synchronized (this) {
            hit = current.get();
            if (hit != null && fp.equals(hit.fingerprint)) {
                return hit;
            }
            try {
                Holder next;
                if (settings.isS3()) {
                    validateS3(settings);
                    next = new Holder(fp, null, new S3ObjectStorage(settings), settings);
                } else {
                    if (StrUtil.isBlank(signSecret)) {
                        throw BizException.system("存储签名密钥为空（应注入 light.pwd.private-key）");
                    }
                    LocalObjectStorage store =
                            new LocalObjectStorage(
                                    settings.getLocalRoot(), settings.getSignSecret(), settings.getApiPrefix());
                    next = new Holder(fp, store, null, settings);
                }
                current.set(next);
                log.info(
                        "storage store rebuilt, provider={}, access_mode={}, chunk={}",
                        settings.getProvider(),
                        settings.getAccessMode(),
                        settings.getChunkSizeBytes());
                return next;
            } catch (Exception ex) {
                if (hit != null) {
                    log.error("storage reload failed, keep old store: {}", ex.getMessage());
                    return hit;
                }
                if (ex instanceof BizException biz) {
                    throw biz;
                }
                throw BizException.system("初始化对象存储失败");
            }
        }
    }

    private void validateS3(StorageSettings settings) {
        if (StrUtil.isBlank(settings.getS3Bucket())) {
            throw BizException.system("provider=s3 时必须配置 storage.s3.bucket");
        }
        if (StrUtil.isBlank(settings.getS3AccessKey()) || StrUtil.isBlank(settings.getS3SecretKey())) {
            throw BizException.system("provider=s3 时必须配置 storage.s3.access_key 与 secret_key");
        }
    }

    private record Holder(
            String fingerprint, LocalObjectStorage store, S3ObjectStorage s3, StorageSettings settings) {
    }
}
