package io.github.jiangbyte.light.portal.infrastructure.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.shared.cache.appcfg.AppConfigService;
import io.github.jiangbyte.light.shared.core.util.SafeIn;
import io.github.jiangbyte.light.portal.infrastructure.dao.config.po.SysConfig;
import io.github.jiangbyte.light.portal.infrastructure.dao.config.SysConfigMapper;

import java.util.Collection;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * sys_config 动态配置读取辅助：经 Redis 代际缓存热更新。
 */
@Component
@RequiredArgsConstructor
public class SysConfigReader {

    private final AppConfigService appConfigService;
    private final SysConfigMapper sysConfigMapper;

    /**
     * 按键集合批量读取启用中的配置。
     */
    public List<SysConfig> listEnabled(Collection<String> keys) {
        // 1. 空集合直接返回空列表，避免发出无效 IN 查询
        // 2. 按 SafeIn 分批读取启用状态的配置（status=1）
        return SafeIn.query(
                keys,
                chunk ->
                        sysConfigMapper.selectList(
                                new LambdaQueryWrapper<SysConfig>()
                                        .in(SysConfig::getConfigKey, chunk)
                                        .eq(SysConfig::getStatus, 1)));
    }

    /**
     * 读取字符串配置值，缺失或未启用时回落默认值。
     */
    public String strValue(String key, String defaultValue) {
        return appConfigService.getString(key, defaultValue);
    }

    /**
     * 读取整型配置值，缺失、未启用或不可解析时回落默认值。
     */
    public int intValue(String key, int defaultValue) {
        return appConfigService.getInt(key, defaultValue);
    }

    /**
     * 读取布尔配置值，缺失或不可解析时回落默认值。
     */
    public boolean boolValue(String key, boolean defaultValue) {
        return appConfigService.getBool(key, defaultValue);
    }
}
