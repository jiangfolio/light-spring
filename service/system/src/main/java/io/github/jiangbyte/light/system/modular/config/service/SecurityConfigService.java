package io.github.jiangbyte.light.system.modular.config.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.page.PageParam;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.system.core.support.AppConfigSupport;
import io.github.jiangbyte.light.system.core.support.ConfigValidator;
import io.github.jiangbyte.light.system.core.support.ReauthSupport;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.modular.config.result.ConfigResult;
import io.github.jiangbyte.light.system.modular.config.param.ConfigUpdateParam;
import io.github.jiangbyte.light.system.modular.config.param.SecurityConfigPageParam;
import io.github.jiangbyte.light.system.modular.config.entity.SysConfig;
import io.github.jiangbyte.light.system.modular.config.mapper.SysConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 网络安全策略配置：仅暴露 auth/captcha/otp/audit/ratelimit 分组。
 */
@Service
@RequiredArgsConstructor
public class SecurityConfigService {

    private final SysConfigMapper configMapper;
    private final AppConfigSupport appConfig;
    private final ReauthSupport reauthSupport;
    private final ConfigValidator configValidator;

    /**
     * 安全配置分页：仅查安全分组。
     */
    public PageResult<ConfigResult> page(SecurityConfigPageParam query) {
        // 1. 解析分页参数
        var page = PageParam.of(query.getPage(), query.getPage_size());
        // 2. 仅查安全分组
        LambdaQueryWrapper<SysConfig> wrapper =
                new LambdaQueryWrapper<SysConfig>()
                        .in(SysConfig::getGroupName, AppConfigSupport.SECURITY_GROUPS)
                        .like(
                                StrUtil.isNotBlank(query.getConfig_key()),
                                SysConfig::getConfigKey,
                                query.getConfig_key())
                        .eq(
                                query.getStatus() != null,
                                SysConfig::getStatus,
                                (query.getStatus() == null ? 1 : query.getStatus()))
                        .orderByAsc(SysConfig::getId);
        Page<SysConfig> result =
                configMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(this::toConfigItem).toList(),
                page.page(),
                page.pageSize(),
                result.getTotal());
    }

    /**
     * 安全配置更新：需二次确认；键必须属于安全分组。
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(ConfigUpdateParam req) {
        long operator = CurrentUser.userId();
        // 1. 二次确认票据（一次性）
        reauthSupport.require(operator);
        // 2. 批量加载（500 一批，禁止循环内单查），校验存在且属于安全分组
        java.util.List<String> keys =
                req.getItems().stream().map(i -> i.getConfigKey().trim()).toList();
        java.util.List<SysConfig> loaded = new java.util.ArrayList<>();
        for (int i = 0; i < keys.size(); i += 500) {
            loaded.addAll(
                    configMapper.selectList(
                            new LambdaQueryWrapper<SysConfig>()
                                    .in(SysConfig::getConfigKey, keys.subList(i, Math.min(i + 500, keys.size())))));
        }
        java.util.Map<String, SysConfig> rowByKey = new java.util.LinkedHashMap<>();
        for (SysConfig row : loaded) {
            rowByKey.put(row.getConfigKey(), row);
        }
        for (String key : keys) {
            SysConfig row = rowByKey.get(key);
            if (row == null) {
                throw BizException.of(404, "配置不存在：" + key);
            }
            if (!appConfig.isSecurityGroup(row.getGroupName())) {
                throw BizException.forbidden("非安全配置不可由此接口更新：" + key);
            }
        }
        // 3. 按 value_type 校验并逐个组装待写行
        java.util.Map<String, String> submitted = new java.util.HashMap<>();
        java.util.List<SysConfig> toSave = new java.util.ArrayList<>();
        for (var item : req.getItems()) {
            String key = item.getConfigKey().trim();
            SysConfig row = rowByKey.get(key);
            String value = StrUtil.trimToEmpty(item.getConfigValue());
            ConfigValidator.validateValue(row.getValueType(), value);
            ConfigValidator.validateBounds(row.getConfigKey(), row.getValueType(), value);
            ConfigValidator.validateEnums(row.getConfigKey(), value);
            SysConfig patch = new SysConfig();
            patch.setId(row.getId());
            patch.setConfigValue(value);
            patch.setUpdatedBy(operator);
            toSave.add(patch);
            submitted.put(key, value);
        }
        // 3.1 空闲超时不得超过绝对会话有效期
        configValidator.validateIdleVsTokenTTL(submitted);
        // 4. 落库并推进配置代际
        for (SysConfig patch : toSave) {
            configMapper.updateById(patch);
        }
        appConfig.invalidate();
        io.github.jiangbyte.light.common.audit.AuditSummary.set("更新安全配置 " + toSave.size() + " 项");
    }

    private ConfigResult toConfigItem(SysConfig row) {
        ConfigResult item = BeanUtil.toBean(row, ConfigResult.class);
        if (ConfigValidator.isSecretConfigKey(row.getConfigKey())) {
            item.setConfigValue(ConfigValidator.maskTail(item.getConfigValue(), 4));
        }
        return item;
    }
}
