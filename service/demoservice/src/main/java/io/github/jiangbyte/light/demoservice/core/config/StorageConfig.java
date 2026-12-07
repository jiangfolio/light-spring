package io.github.jiangbyte.light.demoservice.core.config;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.common.storage.LocalObjectStorage;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 本地对象存储装配：绑定 light.storage 配置并注册 LocalObjectStorage。 */
@Data
@Configuration
@ConfigurationProperties(prefix = "light.storage")
public class StorageConfig {

  /** 存储根目录（相对路径基于进程工作目录解析） */
  private String root;

  /** 签名 URL 的 HMAC 密钥 */
  private String signSecret;

  /** 分片上传的标准分片大小（字节） */
  private long chunkSize = 8L * 1024 * 1024;

  /** 单次分片上传允许的最大分片数 */
  private long maxParts = 10000;

  /** 上传会话过期秒数（对齐 storage.upload_expire_seconds，默认 86400） */
  private long uploadExpireSeconds = 86400;

  /** 启动时兜底校验存储配置，避免空值/非法值带入运行期。 */
  @PostConstruct
  public void check() {
    // 1. root 缺省时回落到默认目录，保证 LocalObjectStorage 可创建
    if (StrUtil.isBlank(root)) {
      root = "data/storage/objects";
    }
    // 2. 分片大小与分片数必须为正，否则分片上传无法工作
    if (chunkSize <= 0) {
      chunkSize = 8L * 1024 * 1024;
    }
    if (maxParts <= 0) {
      maxParts = 10000;
    }
    // 3. 上传过期秒数非法时回落默认
    if (uploadExpireSeconds <= 0) {
      uploadExpireSeconds = 86400;
    }
  }

  /** 构建本地对象存储实例。 */
  @Bean
  public LocalObjectStorage localObjectStorage() {
    // 签名 URL 为相对路径（对齐 gozero），第三参为 APIPrefix
    return new LocalObjectStorage(root, signSecret, "/api/v1");
  }
}
