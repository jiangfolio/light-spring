package io.github.jiangbyte.light.system.cases.config.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.api.config.param.ConfigDetailParam;
import io.github.jiangbyte.light.system.api.config.result.ConfigResult;
import io.github.jiangbyte.light.system.api.config.param.ConfigPageParam;
import io.github.jiangbyte.light.system.api.config.result.ConfigPublicItemResult;
import io.github.jiangbyte.light.system.api.config.result.ConfigPublicResult;
import io.github.jiangbyte.light.system.api.config.param.ConfigUpdateParam;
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
 * 系统配置管理：通用配置页（非安全分组）、公开白名单与批量更新。
 */
@Service
@RequiredArgsConstructor
public class ConfigManageCase implements IConfigManageCase {

    private final IConfigRepository repository;
    private final IConfigService domainService;
    private final IAppConfigPort appConfig;
    private final IReauthPort reauthSupport;
    private final IConfigValidationPort configValidator;
    private final ICurrentUserPort currentUser;
    private final IAuditPort audit;

    /**
     * 配置详情（id / config_key 至少一个，id 优先）。
     */
    @Override
    public ConfigResult detail(ConfigDetailParam query) {
        // 1. 入参：id 或 config_key 至少一个
        ConfigEntity row = null;
        if (query.getId() != null) {
            row = repository.findById(query.getId());
        } else if (StrUtil.isNotBlank(query.getConfig_key())) {
            row = repository.findByKey(query.getConfig_key().trim());
        } else {
            throw BizException.badRequest("id 与 config_key 至少传一个");
        }
        if (row == null) {
            throw BizException.badRequest("配置不存在");
        }
        // 2. 安全分组禁止走通用 detail（须用 /config/security）
        if (domainService.isSecurityGroup(row.getGroupName())) {
            throw BizException.forbidden("安全配置请使用专用接口");
        }
        return toConfigItem(row);
    }

    /**
     * 通用配置分页：默认排除已有专属管理页的分组（安全组 + storage）； group_name 仅允许点名 storage 等非安全分组。
     */
    @Override
    public PageResult<ConfigResult> page(ConfigPageParam query) {
        // 1. group_name 合法性：安全分组不允许在通用页查看
        String group = StrUtil.blankToDefault(query.getGroup_name(), "").trim();
        if (!group.isEmpty() && domainService.isSecurityGroup(group)) {
            throw BizException.forbidden("请使用安全配置接口查询");
        }
        if (!group.isEmpty() && !domainService.isGeneralNamedGroup(group)) {
            throw BizException.forbidden("不支持的配置分组");
        }
        // 2. 解析分页参数
        PageParam.ResolvedPage page = PageParam.of(query.getPage(), query.getPage_size());
        // 3. 组装过滤：点名分组时按组过滤；否则排除全部受管分组
        Integer status = query.getStatus();
        PageResult<ConfigEntity> result;
        if (!group.isEmpty()) {
            result =
                    repository.pageInGroups(
                            page.page(),
                            page.pageSize(),
                            List.of(group),
                            query.getConfig_key(),
                            status);
        } else {
            List<String> managed = new ArrayList<>(domainService.securityGroups());
            managed.addAll(domainService.generalNamedGroups());
            result =
                    repository.pageExcludingGroups(
                            page.page(),
                            page.pageSize(),
                            managed,
                            query.getConfig_key(),
                            status);
        }
        return result.withItems(result.getItems().stream().map(this::toConfigItem).toList());
    }

    /**
     * 公开配置白名单（无鉴权端点，仅返回硬编码白名单键）。
     */
    @Override
    public ConfigPublicResult publicConfigs() {
        // 1. 仅按代码白名单批量取启用项，禁止猜 key 扩大暴露面
        var rows = appConfig.listByKeys(domainService.publicKeys());
        List<ConfigPublicItemResult> items =
                domainService.publicKeys().stream()
                        .filter(rows::containsKey)
                        .map(rows::get)
                        .map(v -> BeanUtil.toBean(v, ConfigPublicItemResult.class))
                        .toList();
        // 2. 组装响应（不含 id / remark / 审计字段）
        ConfigPublicResult resp = new ConfigPublicResult();
        resp.setItems(items);
        return resp;
    }

    /**
     * 批量更新配置：按键定位；安全分组拒绝（走专用接口）；存储安全字段需二次确认。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ConfigUpdateParam req) {
        long operator = currentUser.userId();
        // 1. 收集键值（去重、trim），禁止隐式创建
        LinkedHashMap<String, String> valueByKey = new LinkedHashMap<>();
        List<String> keys = new ArrayList<>();
        for (var item : req.getItems()) {
            String key = StrUtil.trimToEmpty(item.getConfigKey());
            if (key.isEmpty()) {
                throw BizException.badRequest("config_key 不能为空");
            }
            if (valueByKey.containsKey(key)) {
                throw BizException.badRequest("配置键重复：" + key);
            }
            valueByKey.put(key, StrUtil.trimToEmpty(item.getConfigValue()));
            keys.add(key);
        }
        // 2. 批量加载并校验存在性；安全分组禁止走通用更新
        Map<String, ConfigEntity> rowByKey = new LinkedHashMap<>();
        for (ConfigEntity row : repository.findByKeys(keys)) {
            rowByKey.put(row.getConfigKey(), row);
        }
        for (String key : keys) {
            ConfigEntity row = rowByKey.get(key);
            if (row == null) {
                throw BizException.of(404, "配置不存在：" + key);
            }
            if (domainService.isSecurityGroup(row.getGroupName())) {
                throw BizException.forbidden("安全配置请使用安全配置接口更新：" + key);
            }
        }
        // 3. 存储安全字段变更须二次确认；其余键有票据则校验
        if (domainService.needsStorageSecurityReauth(keys)) {
            reauthSupport.require(operator);
        } else {
            reauthSupport.validateIfPresent(operator);
        }
        // 4. 按 value_type 与业务边界校验；密钥空串=保持原值，掩码值拒写
        List<ConfigEntity> toSave = new ArrayList<>();
        Map<String, String> submitted = new HashMap<>();
        for (String key : keys) {
            ConfigEntity row = rowByKey.get(key);
            String value = valueByKey.get(key);
            if (domainService.isSecretConfigKey(key) && value.isEmpty()) {
                continue;
            }
            if (domainService.isSecretConfigKey(key) && value.startsWith("****")) {
                throw BizException.badRequest("请重新输入完整密钥，勿提交掩码值：" + key);
            }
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
        if (toSave.isEmpty()) {
            return;
        }
        // 5. 跨键校验（存储访问模式 / provider 密钥）
        configValidator.validateStorageAccessMode(submitted);
        configValidator.validateStorageProviderSecrets(submitted);
        // 6. 落库并推进配置代际
        for (ConfigEntity patch : toSave) {
            repository.updateValue(patch.getId(), patch.getConfigValue(), operator);
        }
        appConfig.invalidate();
        audit.setSummary("批量更新配置 " + toSave.size() + " 项");
    }

    private ConfigResult toConfigItem(ConfigEntity row) {
        ConfigResult item = BeanUtil.toBean(row, ConfigResult.class);
        if (ConfigMasking.isSecretConfigKey(row.getConfigKey())) {
            item.setConfigValue(ConfigMasking.maskTail(item.getConfigValue(), 4));
        }
        return item;
    }
}
