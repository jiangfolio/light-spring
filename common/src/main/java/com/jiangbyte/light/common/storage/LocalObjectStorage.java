package com.jiangbyte.light.common.storage;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.jiangbyte.light.common.exception.BizException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Locale;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.Getter;

/** 本地内容寻址对象存储，提供 HMAC 签名 URL（S3 对等形态）。 */
public class LocalObjectStorage {

  @Getter private final Path root;
  private final String signSecret;

  /** API 前缀，签名相对路径用（对齐 gozero Local.APIPrefix） */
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

  /** 生成带签名的上传/下载相对 URL（对齐 gozero SignLocalURL：path?query，无绝对基址）。 */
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
