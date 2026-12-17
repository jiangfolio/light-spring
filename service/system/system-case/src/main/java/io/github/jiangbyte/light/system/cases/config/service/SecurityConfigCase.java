package io.github.jiangbyte.light.system.cases.config.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.api.config.result.ConfigResult;
import io.github.jiangbyte.light.system.api.config.param.ConfigUpdateParam;
import io.github.jiangbyte.light.system.api.config.param.SecurityConfigPageParam;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.domain.config.model.valobj.ConfigMasking;
import io.github.jiangbyte.light.system.domain.config.adapter.repository.IConfigRepository;
import io.github.jiangbyte.light.system.domain.config.model.entity.ConfigEntity;
import io.github.jiangbyte.light.system.domain.config.service.IConfigService;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAuditPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAppConfigPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IConfigValidationPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IReauthPort;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.types.page.PageParam;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 网络安全策略配置：仅暴露 auth/captcha/otp/audit/ratelimit 分组。
 */
@Service
@RequiredArgsConstructor
public class SecurityConfigCase implements ISecurityConfigCase {

    private final IConfigRepository repository;
    private final IConfigService domainService;
    private final IAppConfigPort appConfig;
    private final IReauthPort reauthSupport;
    private final IConfigValidationPort configValidator;
    private final ICurrentUserPort currentUser;
    private final IAuditPort audit;

    /**
     * 安全配置分页：仅查安全分组。
     */
    @Override
    public PageResult<ConfigResult> page(SecurityConfigPageParam query) {
        // 1. 解析分页参数
        PageParam.ResolvedPage page = PageParam.of(query.getPage(), query.getPage_size());
        // 2. 仅查安全分组
        Integer status = query.getStatus();
        PageResult<ConfigEntity> result =
                repository.pageInGroups(
                        page.page(),
                        page.pageSize(),
                        domainService.securityGroups(),
                        query.getConfig_key(),
                        status);
        return result.withItems(result.getItems().stream().map(this::toConfigItem).toList());
    }

    /**
     * 安全配置更新：需二次确认；键必须属于安全分组。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ConfigUpdateParam req) {
        long operator = currentUser.userId();
        // 1. 二次确认票据（一次性）
        reauthSupport.require(operator);
        // 2. 批量加载，校验存在且属于安全分组
        List<String> keys =
                req.getItems().stream().map(i -> i.getConfigKey().trim()).toList();
        Map<String, ConfigEntity> rowByKey = new LinkedHashMap<>();
        for (ConfigEntity row : repository.findByKeys(keys)) {
            rowByKey.put(row.getConfigKey(), row);
        }
        for (String key : keys) {
            ConfigEntity row = rowByKey.get(key);
            if (row == null) {
                throw BizException.of(404, "配置不存在：" + key);
            }
            if (!domainService.isSecurityGroup(row.getGroupName())) {
                throw BizException.forbidden("非安全配置不可由此接口更新：" + key);
            }
        }
        // 3. 按 value_type 校验并逐个组装待写行
        Map<String, String> submitted = new HashMap<>();
        List<ConfigEntity> toSave = new ArrayList<>();
        for (var item : req.getItems()) {
            String key = item.getConfigKey().trim();
            ConfigEntity row = rowByKey.get(key);
            String value = StrUtil.trimToEmpty(item.getConfigValue());
            domainService.validateValue(row.getValueType(), value);
            domainService.validateBounds(row.getConfigKey(), row.getValueType(), value);
            domainService.validateEnums(row.getConfigKey(), value);
            ConfigEntity patch = new ConfigEntity();
            patch.setId(row.getId());
            patch.setConfigValue(value);
            patch.setUpdatedBy(operator);
            toSave.add(patch);
            submitted.put(key, value);
        }
        // 3.1 空闲超时不得超过绝对会话有效期
        configValidator.validateIdleVsTokenTTL(submitted);
        // 4. 落库并推进配置代际
        for (ConfigEntity patch : toSave) {
            repository.updateValue(patch.getId(), patch.getConfigValue(), operator);
        }
        appConfig.invalidate();
        audit.setSummary("更新安全配置 " + toSave.size() + " 项");
    }

    private ConfigResult toConfigItem(ConfigEntity row) {
        ConfigResult item = BeanUtil.toBean(row, ConfigResult.class);
        if (ConfigMasking.isSecretConfigKey(row.getConfigKey())) {
            item.setConfigValue(ConfigMasking.maskTail(item.getConfigValue(), 4));
        }
        return item;
    }
}
