package io.github.jiangbyte.light.common.storage;

import cn.hutool.core.util.StrUtil;
import lombok.Builder;
import lombok.Value;

/** 运行时存储配置快照（来自 sys_config，可热更新）。 */
@Value
@Builder
public class StorageSettings {

  /** 默认分片大小 8MiB */
  public static final long DEFAULT_CHUNK_SIZE = 8L * 1024 * 1024;

  /** 默认单对象上限 32GiB */
  public static final long DEFAULT_MAX_OBJECT_BYTES = 32L * 1024 * 1024 * 1024;

  /** max_parts 上限 */
  public static final int DEFAULT_MAX_PARTS_CAP = 10000;

  /** 默认上传会话过期（秒） */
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

  /** 进程注入：HMAC 签名密钥（对齐 gozero = PwdCipher.PrivateKey） */
  String signSecret;

  /** 进程注入：API 前缀，如 /api/v1（对齐 gozero Local.APIPrefix） */
  String apiPrefix;

  /** 进程注入：允许 http 的 PublicBaseURL（本地调试） */
  boolean allowInsecurePublicUrl;

  /** 由 chunk_size + max_object 推导 max_parts，上限 10000。 */
  public int maxParts() {
    long chunk = chunkSizeBytes > 0 ? chunkSizeBytes : DEFAULT_CHUNK_SIZE;
    long maxObj = maxObjectBytes > 0 ? maxObjectBytes : DEFAULT_MAX_OBJECT_BYTES;
    long parts = (maxObj + chunk - 1) / chunk;
    if (parts < 1) {
      parts = 1;
    }
    return (int) Math.min(parts, DEFAULT_MAX_PARTS_CAP);
  }

  /** 指纹：配置变更时用于懒重建 Store。 */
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
        StrUtil.blankToDefault(allowedExtensions, ""));
  }

  /** 公开读 URL；access_mode 非 public 时返回空串（与 gozero AssemblePublicURL 一致）。 */
  public String assemblePublicUrl(String objectKey) {
    if (!isPublicAccess() || StrUtil.isBlank(publicBaseUrl)) {
      return "";
    }
    String base = StrUtil.removeSuffix(publicBaseUrl, "/");
    return base
        + "/api/v1/file/public?key="
        + java.net.URLEncoder.encode(
            StrUtil.blankToDefault(objectKey, ""), java.nio.charset.StandardCharsets.UTF_8);
  }

  public boolean isPublicAccess() {
    return "public".equalsIgnoreCase(StrUtil.blankToDefault(accessMode, "private"));
  }
}
