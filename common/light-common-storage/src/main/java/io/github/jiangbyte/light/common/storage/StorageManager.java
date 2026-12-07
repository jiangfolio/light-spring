package io.github.jiangbyte.light.common.storage;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.common.exception.BizException;
import java.net.URI;
import java.util.concurrent.atomic.AtomicReference;
import lombok.extern.slf4j.Slf4j;

/**
 * 按 sys_config 指纹懒重建本地 Store；配置热更新后无需重启。 进程级：signSecret / apiPrefix / allowInsecurePublicUrl
 * 由构造注入（对齐 gozero Manager）。
 */
@Slf4j
public class StorageManager {

  private final StorageConfigSource configSource;
  private final String signSecret;
  private final String apiPrefix;

  /** 本地调试：允许 http 的 PublicBaseURL（对齐 gozero） */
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

  /** 解析当前 sys_config 并返回匹配的 Store；指纹变化时重建，失败保留旧实例。 */
  public LocalObjectStorage store() {
    return ensure().store;
  }

  /** 当前运行时配置快照（含推导的 max_parts）。 */
  public StorageSettings settings() {
    return ensure().settings;
  }

  /**
   * 清理过期未完成分片（对齐 gozero store.GCExpired；由调用方定时触发）。
   *
   * @return 删除的会话目录数
   */
  public int gcExpired() {
    // 1. 取当前 Store 与上传过期秒数
    Holder holder = ensure();
    long now = java.time.Instant.now().getEpochSecond();
    long expireSec = holder.settings.getUploadExpireSeconds();
    // 2. 委托本地 Store 扫描 .uploads
    return holder.store.gcExpired(now, expireSec);
  }

  /** 从配置源组装 Settings（每次 Get 都会读配置，缓存命中由 AppConfig 代际层负责）。 */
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
        if (StrUtil.isBlank(signSecret)) {
          throw BizException.system("存储签名密钥为空（应注入 light.pwd.private-key）");
        }
        // 签名 URL 为相对路径（对齐 gozero SignLocalURL）；不拼绝对基址
        LocalObjectStorage store =
            new LocalObjectStorage(
                settings.getLocalRoot(), settings.getSignSecret(), settings.getApiPrefix());
        Holder next = new Holder(fp, store, settings);
        current.set(next);
        log.info(
            "storage store rebuilt, provider={}, access_mode={}, root={}, chunk={}",
            settings.getProvider(),
            settings.getAccessMode(),
            settings.getLocalRoot(),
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

  private record Holder(String fingerprint, LocalObjectStorage store, StorageSettings settings) {}
}
