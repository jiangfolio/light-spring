package io.github.jiangbyte.light.portal.modular.config.service;

import io.github.jiangbyte.light.portal.modular.config.convert.ConfigPublicConvert;
import io.github.jiangbyte.light.portal.modular.config.dto.ConfigPublicItem;
import io.github.jiangbyte.light.portal.modular.config.dto.ConfigPublicResp;
import io.github.jiangbyte.light.portal.modular.config.entity.SysConfig;
import io.github.jiangbyte.light.portal.modular.config.model.SysConfigReader;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 配置-公开访问：按白名单返回前端校验所需的密码 / 验证码 / OTP 公开策略。
 */
@Service
@RequiredArgsConstructor
public class ConfigPublicService {

    /**
     * 允许公开的白名单键（与前端 parseAuthPublicPolicy 对齐，禁止把存储密钥等敏感配置暴露出去）
     */
    private static final List<String> PUBLIC_KEYS =
            List.of(
                    "auth.password_min_len",
                    "auth.password_complexity_enabled",
                    "captcha.length",
                    "otp.email_length");

    private final SysConfigReader sysConfigReader;
    private final ConfigPublicConvert configPublicConvert;

    /**
     * 读取公开配置条目。
     */
    public ConfigPublicResp listPublic() {
        // 1. 一次性批量读取白名单内启用配置
        List<SysConfig> rows = sysConfigReader.listEnabled(PUBLIC_KEYS);
        // 2. 转为按键索引，便于按白名单顺序稳定输出
        Map<String, SysConfig> byKey =
                rows.stream()
                        .collect(Collectors.toMap(SysConfig::getConfigKey, Function.identity(), (a, b) -> a));
        // 3. 按白名单顺序组装条目，缺失的配置项跳过（前端有默认值兜底）
        List<ConfigPublicItem> items = new ArrayList<>(PUBLIC_KEYS.size());
        for (String key : PUBLIC_KEYS) {
            SysConfig row = byKey.get(key);
            if (row == null) {
                continue;
            }
            items.add(configPublicConvert.toItem(row));
        }
        ConfigPublicResp resp = new ConfigPublicResp();
        resp.setItems(items);
        return resp;
    }
}
