package com.jiangbyte.light.system.core.config;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiangbyte.light.common.appcfg.AppConfigItem;
import com.jiangbyte.light.common.appcfg.AppConfigService;
import com.jiangbyte.light.common.storage.StorageManager;
import com.jiangbyte.light.system.modular.config.entity.SysConfig;
import com.jiangbyte.light.system.modular.config.mapper.SysConfigMapper;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 存储进程级装配：对齐 gozero NewManager(appCfg, AllowInsecurePublicURL, …, PwdCipher.PrivateKey, "/api/v1")。
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "light.storage")
public class StorageConfig {

  /** 本地调试：允许 http 的 PublicBaseURL（对齐 gozero AllowInsecurePublicURL） */
  private boolean allowInsecurePublicUrl = false;

  @Bean
  public AppConfigService appConfigService(
      StringRedisTemplate redis, SysConfigMapper configMapper) {
    return new AppConfigService(
        redis,
        () -> {
          List<SysConfig> rows =
              configMapper.selectList(
                  new LambdaQueryWrapper<SysConfig>().eq(SysConfig::getStatus, 1));
          List<AppConfigItem> items = new ArrayList<>(rows.size());
          for (SysConfig row : rows) {
            AppConfigItem item = new AppConfigItem();
            item.setConfigKey(row.getConfigKey());
            item.setConfigValue(row.getConfigValue());
            item.setValueType(row.getValueType());
            item.setGroupName(row.getGroupName());
            item.setStatus(row.getStatus());
            items.add(item);
          }
          return items;
        });
  }

  @Bean
  public StorageManager storageManager(
      AppConfigService appConfigService, @Value("${light.pwd.private-key}") String pwdPrivateKey) {
    // 1. 签名密钥 = SM2 私钥（对齐 gozero：SignSecret 复用 PwdCipher.PrivateKey）
    String secret = StrUtil.blankToDefault(pwdPrivateKey, "");
    if (StrUtil.isBlank(secret)) {
      throw new IllegalStateException("light.pwd.private-key 不能为空（同时作为本地存储签名密钥）");
    }
    // 2. APIPrefix 代码注入 /api/v1；签名 URL 为相对路径，不配 api-base-url
    return new StorageManager(appConfigService, secret, "/api/v1", allowInsecurePublicUrl);
  }
}
