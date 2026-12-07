package io.github.jiangbyte.light.system.core.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.appcfg.AppConfigService;
import io.github.jiangbyte.light.system.modular.config.entity.SysConfig;
import io.github.jiangbyte.light.system.modular.config.mapper.SysConfigMapper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** sys_config 动态配置读取：经 Redis 代际缓存热更新，键名与初始化 SQL 保持一致。 */
@Component
@RequiredArgsConstructor
public class AppConfigSupport {

  /** 公开配置白名单（前端 /config/public 允许读取的键）。 */
  public static final List<String> PUBLIC_KEYS =
      List.of(
          "auth.password_min_len",
          "auth.password_complexity_enabled",
          "auth.password_expire_days",
          "captcha.length",
          "auth.idle_timeout_seconds",
          "otp.email_length");

  /** 网络安全配置分组（安全配置页专用的非存储分组）。 */
  public static final List<String> SECURITY_GROUPS =
      List.of("auth", "captcha", "otp", "audit", "ratelimit");

  /** 存储分组中需二次确认的敏感键。 */
  public static final List<String> STORAGE_SENSITIVE_KEYS =
      List.of("storage.s3.access_key", "storage.s3.secret_key");

  private final AppConfigService appConfigService;
  private final SysConfigMapper configMapper;

  /** 读单个键值；缺失或停用返回默认值。 */
  public String get(String key, String def) {
    return appConfigService.getString(key, def);
  }

  public int getInt(String key, int def) {
    return appConfigService.getInt(key, def);
  }

  public boolean getBool(String key, boolean def) {
    return appConfigService.getBool(key, def);
  }

  /** 配置写路径后推进代际，使 system/portal 等共用 Redis 的读侧立刻回源。 */
  public void invalidate() {
    appConfigService.invalidate();
  }

  /** 按键白名单批量取启用配置（500 一批，保留原始键序）。 */
  public Map<String, SysConfig> listByKeys(Collection<String> keys) {
    List<String> distinct = keys.stream().distinct().toList();
    if (distinct.isEmpty()) {
      return Collections.emptyMap();
    }
    Map<String, SysConfig> result = new LinkedHashMap<>();
    // 1. 分批查询避免超长 IN
    for (int i = 0; i < distinct.size(); i += 500) {
      List<String> chunk = distinct.subList(i, Math.min(i + 500, distinct.size()));
      List<SysConfig> rows =
          configMapper.selectList(
              new LambdaQueryWrapper<SysConfig>()
                  .in(SysConfig::getConfigKey, chunk)
                  .eq(SysConfig::getStatus, 1));
      for (SysConfig row : rows) {
        result.put(row.getConfigKey(), row);
      }
    }
    // 2. 未命中的键保留空占位，调用方无需判空
    for (String key : distinct) {
      result.putIfAbsent(key, null);
    }
    return result;
  }

  /** 判断分组是否属于安全分组。 */
  public boolean isSecurityGroup(String group) {
    return group != null && SECURITY_GROUPS.contains(group);
  }

  /** 取分组键集合（供更新链路校验）。 */
  public List<String> groupsOfKeys(List<String> keys) {
    if (keys == null || keys.isEmpty()) {
      return new ArrayList<>();
    }
    List<String> groups = new ArrayList<>();
    for (String key : keys) {
      SysConfig row =
          configMapper.selectOne(
              new LambdaQueryWrapper<SysConfig>()
                  .select(SysConfig::getGroupName)
                  .eq(SysConfig::getConfigKey, key.trim()));
      if (row != null && row.getGroupName() != null) {
        groups.add(row.getGroupName());
      }
    }
    return groups;
  }
}
