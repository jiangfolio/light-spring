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
import io.github.jiangbyte.light.common.appcfg.AppConfigItem;
import io.github.jiangbyte.light.system.modular.config.param.ConfigDetailParam;
import io.github.jiangbyte.light.system.modular.config.result.ConfigResult;
import io.github.jiangbyte.light.system.modular.config.param.ConfigPageParam;
import io.github.jiangbyte.light.system.modular.config.result.ConfigPublicItemResult;
import io.github.jiangbyte.light.system.modular.config.result.ConfigPublicResult;
import io.github.jiangbyte.light.system.modular.config.param.ConfigUpdateParam;
import io.github.jiangbyte.light.system.modular.config.entity.SysConfig;
import io.github.jiangbyte.light.system.modular.config.mapper.SysConfigMapper;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 系统配置管理：通用配置页（非安全分组）、公开白名单与批量更新。
 */
@Service
@RequiredArgsConstructor
public class ConfigManageService {

    /**
     * 通用配置页允许按 group_name 点名的非安全分组。
     */
    private static final List<String> GENERAL_NAMED_GROUPS = List.of("storage");

    private final SysConfigMapper configMapper;
    private final AppConfigSupport appConfig;
    private final ReauthSupport reauthSupport;
    private final ConfigValidator configValidator;

    /**
     * 配置详情（id / config_key 至少一个，id 优先）。
     */
    public ConfigResult detail(ConfigDetailParam query) {
        // 1. 入参：id 或 config_key 至少一个
        SysConfig row = null;
        if (query.getId() != null) {
            row = configMapper.selectById(query.getId());
        } else if (StrUtil.isNotBlank(query.getConfig_key())) {
            row =
                    configMapper.selectOne(
                            new LambdaQueryWrapper<SysConfig>()
                                    .eq(SysConfig::getConfigKey, query.getConfig_key().trim()));
        } else {
            throw BizException.badRequest("id 与 config_key 至少传一个");
        }
        if (row == null) {
            throw BizException.badRequest("配置不存在");
        }
        // 2. 安全分组禁止走通用 detail（须用 /config/security）
        if (appConfig.isSecurityGroup(row.getGroupName())) {
            throw BizException.forbidden("安全配置请使用专用接口");
        }
        return toConfigItem(row);
    }

    /**
     * 通用配置分页：默认排除已有专属管理页的分组（安全组 + storage）； group_name 仅允许点名 storage 等非安全分组。
     */
    public PageResult<ConfigResult> page(ConfigPageParam query) {
        // 1. group_name 合法性：安全分组不允许在通用页查看
        String group = StrUtil.blankToDefault(query.getGroup_name(), "").trim();
        if (!group.isEmpty() && appConfig.isSecurityGroup(group)) {
            throw BizException.forbidden("请使用安全配置接口查询");
        }
        if (!group.isEmpty() && !GENERAL_NAMED_GROUPS.contains(group)) {
            throw BizException.forbidden("不支持的配置分组");
        }
        // 2. 解析分页参数
        var page = PageParam.of(query.getPage(), query.getPage_size());
        // 3. 组装过滤：点名分组时按组过滤；否则排除全部受管分组
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        if (!group.isEmpty()) {
            wrapper.eq(SysConfig::getGroupName, group);
        } else {
            List<String> managed = new java.util.ArrayList<>(AppConfigSupport.SECURITY_GROUPS);
            managed.addAll(GENERAL_NAMED_GROUPS);
            wrapper.notIn(SysConfig::getGroupName, managed);
        }
        wrapper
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
     * 公开配置白名单（无鉴权端点，仅返回硬编码白名单键）。
     */
    public ConfigPublicResult publicConfigs() {
        // 1. 仅按代码白名单批量取启用项，禁止猜 key 扩大暴露面
        var rows = appConfig.listByKeys(AppConfigSupport.PUBLIC_KEYS);
        List<ConfigPublicItemResult> items =
                AppConfigSupport.PUBLIC_KEYS.stream()
                        .filter(rows::containsKey)
                        .map(rows::get)
                        .map(this::toPublicItem)
                        .toList();
        // 2. 组装响应（不含 id / remark / 审计字段）
        ConfigPublicResult resp = new ConfigPublicResult();
        resp.setItems(items);
        return resp;
    }

    /**
     * 批量更新配置：按键定位；安全分组拒绝（走专用接口）；存储安全字段需二次确认。
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(ConfigUpdateParam req) {
        long operator = CurrentUser.userId();
        // 1. 收集键值（去重、trim），禁止隐式创建
        java.util.LinkedHashMap<String, String> valueByKey = new java.util.LinkedHashMap<>();
        java.util.List<String> keys = new java.util.ArrayList<>();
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
        // 2. 批量加载并校验存在性；安全分组禁止走通用更新（500 一批，禁止循环内单查）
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
            if (appConfig.isSecurityGroup(row.getGroupName())) {
                throw BizException.forbidden("安全配置请使用安全配置接口更新：" + key);
            }
        }
        // 3. 存储安全字段变更须二次确认；其余键有票据则校验
        if (ConfigValidator.needsStorageSecurityReauth(keys)) {
            reauthSupport.require(operator);
        } else {
            reauthSupport.validateIfPresent(operator);
        }
        // 4. 按 value_type 与业务边界校验；密钥空串=保持原值，掩码值拒写
        java.util.List<SysConfig> toSave = new java.util.ArrayList<>();
        java.util.Map<String, String> submitted = new java.util.HashMap<>();
        for (String key : keys) {
            SysConfig row = rowByKey.get(key);
            String value = valueByKey.get(key);
            if (ConfigValidator.isSecretConfigKey(key) && value.isEmpty()) {
                continue;
            }
            if (ConfigValidator.isSecretConfigKey(key) && value.startsWith("****")) {
                throw BizException.badRequest("请重新输入完整密钥，勿提交掩码值：" + key);
            }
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
        if (toSave.isEmpty()) {
            return;
        }
        // 5. 跨键校验（存储访问模式 / provider 密钥）
        configValidator.validateStorageAccessMode(submitted);
        configValidator.validateStorageProviderSecrets(submitted);
        // 6. 落库并推进配置代际
        for (SysConfig patch : toSave) {
            configMapper.updateById(patch);
        }
        appConfig.invalidate();
        io.github.jiangbyte.light.common.audit.AuditSummary.set("批量更新配置 " + toSave.size() + " 项");
    }

    private ConfigResult toConfigItem(SysConfig row) {
        ConfigResult item = BeanUtil.toBean(row, ConfigResult.class);
        if (ConfigValidator.isSecretConfigKey(row.getConfigKey())) {
            item.setConfigValue(ConfigValidator.maskTail(item.getConfigValue(), 4));
        }
        return item;
    }

    private ConfigPublicItemResult toPublicItem(AppConfigItem item) {
        return BeanUtil.toBean(item, ConfigPublicItemResult.class);
    }

    private ConfigPublicItemResult toPublicItem(SysConfig row) {
        return BeanUtil.toBean(row, ConfigPublicItemResult.class);
    }

}
