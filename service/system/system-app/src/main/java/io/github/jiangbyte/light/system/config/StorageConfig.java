package io.github.jiangbyte.light.system.config;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.infrastructure.cache.appcfg.AppConfigItem;
import io.github.jiangbyte.light.infrastructure.cache.appcfg.AppConfigService;
import io.github.jiangbyte.light.infrastructure.cache.CacheOperator;
import io.github.jiangbyte.light.infrastructure.cache.config.CacheAutoConfiguration;
import io.github.jiangbyte.light.infrastructure.storage.StorageManager;
import io.github.jiangbyte.light.system.infrastructure.dao.config.po.SysConfig;
import io.github.jiangbyte.light.system.infrastructure.dao.config.SysConfigMapper;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 存储进程级装配：对齐 gozero NewManager(appCfg, AllowInsecurePublicURL, …, PwdCipher.PrivateKey, "/api/v1")。
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "light.storage")
public class StorageConfig {

    /**
     * 本地调试：允许 http 的 PublicBaseURL（对齐 gozero AllowInsecurePublicURL）
     */
    private boolean allowInsecurePublicUrl = false;

    @Bean
    public AppConfigService appConfigService(
            @Qualifier(CacheAutoConfiguration.REDIS_CACHE_OPERATOR) CacheOperator redisCache,
            SysConfigMapper configMapper) {
        // 配置热缓存跨实例失效，显式选用 Redis（非 Caffeine、非两级固定）
        return new AppConfigService(
                redisCache,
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
