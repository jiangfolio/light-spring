package com.jiangbyte.light.system.modular.config.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jiangbyte.light.common.exception.BizException;
import com.jiangbyte.light.common.page.PageResult;
import com.jiangbyte.light.system.core.support.AppConfigSupport;
import com.jiangbyte.light.system.core.support.CurrentUser;
import com.jiangbyte.light.system.core.support.DateText;
import com.jiangbyte.light.system.core.support.Numbers;
import com.jiangbyte.light.system.core.support.Pages;
import com.jiangbyte.light.system.core.support.ReauthSupport;
import com.jiangbyte.light.system.modular.config.dto.ConfigDtos.ConfigDetailQuery;
import com.jiangbyte.light.system.modular.config.dto.ConfigDtos.ConfigItem;
import com.jiangbyte.light.system.modular.config.dto.ConfigDtos.ConfigPageQuery;
import com.jiangbyte.light.system.modular.config.dto.ConfigDtos.ConfigPublicItem;
import com.jiangbyte.light.system.modular.config.dto.ConfigDtos.ConfigPublicResp;
import com.jiangbyte.light.system.modular.config.dto.ConfigDtos.ConfigUpdateReq;
import com.jiangbyte.light.system.modular.config.entity.SysConfig;
import com.jiangbyte.light.system.modular.config.mapper.SysConfigMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 系统配置管理：通用配置页（非安全分组）、公开白名单与批量更新。 */
@Service
@RequiredArgsConstructor
public class ConfigManageService {

  /** 通用配置页允许按 group_name 点名的非安全分组。 */
  private static final List<String> GENERAL_NAMED_GROUPS = List.of("storage");

  private final SysConfigMapper configMapper;
  private final AppConfigSupport appConfig;
  private final ReauthSupport reauthSupport;

  /** 配置详情（id / config_key 至少一个，id 优先）。 */
  public ConfigItem detail(ConfigDetailQuery query) {
    // 1. 入参：id 或 config_key 至少一个
    SysConfig row = null;
    if (StrUtil.isNotBlank(query.getId())) {
      row = configMapper.selectById(Numbers.requireLong(query.getId(), "id"));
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
    return toItem(row);
  }

  /** 通用配置分页：默认排除已有专属管理页的分组（安全组 + storage）； group_name 仅允许点名 storage 等非安全分组。 */
  public PageResult<ConfigItem> page(ConfigPageQuery query) {
    // 1. group_name 合法性：安全分组不允许在通用页查看
    String group = StrUtil.blankToDefault(query.getGroup_name(), "").trim();
    if (!group.isEmpty() && appConfig.isSecurityGroup(group)) {
      throw BizException.forbidden("请使用安全配置接口查询");
    }
    if (!group.isEmpty() && !GENERAL_NAMED_GROUPS.contains(group)) {
      throw BizException.forbidden("不支持的配置分组");
    }
    // 2. 解析分页参数
    var page = Pages.of(query.getPage(), query.getPage_size());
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
            StrUtil.isNotBlank(query.getStatus()),
            SysConfig::getStatus,
            Numbers.toInt(query.getStatus(), "status", 1))
        .orderByAsc(SysConfig::getId);
    Page<SysConfig> result =
        configMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
    return PageResult.of(
        result.getRecords().stream().map(this::toItem).toList(),
        page.page(),
        page.pageSize(),
        result.getTotal());
  }

  /** 公开配置白名单（无鉴权端点，仅返回硬编码白名单键）。 */
  public ConfigPublicResp publicConfigs() {
    // 1. 仅按代码白名单批量取启用项，禁止猜 key 扩大暴露面
    var rows = appConfig.listByKeys(AppConfigSupport.PUBLIC_KEYS);
    List<ConfigPublicItem> items =
        AppConfigSupport.PUBLIC_KEYS.stream()
            .filter(rows::containsKey)
            .map(
                key -> {
                  SysConfig row = rows.get(key);
                  ConfigPublicItem item = new ConfigPublicItem();
                  item.setConfigKey(row.getConfigKey());
                  item.setConfigValue(row.getConfigValue());
                  item.setValueType(row.getValueType());
                  item.setGroupName(row.getGroupName());
                  return item;
                })
            .toList();
    // 2. 组装响应（不含 id / remark / 审计字段）
    ConfigPublicResp resp = new ConfigPublicResp();
    resp.setItems(items);
    return resp;
  }

  /** 批量更新配置：按键定位；安全分组或 S3 密钥需二次确认。 */
  @Transactional(rollbackFor = Exception.class)
  public void update(ConfigUpdateReq req) {
    long operator = CurrentUser.userId();
    // 1. 逐键校验存在性并定位敏感键
    boolean sensitive = false;
    for (var item : req.getItems()) {
      SysConfig row =
          configMapper.selectOne(
              new LambdaQueryWrapper<SysConfig>()
                  .eq(SysConfig::getConfigKey, item.getConfigKey().trim()));
      if (row == null) {
        throw BizException.badRequest("配置不存在：" + item.getConfigKey());
      }
      if (appConfig.isSecurityGroup(row.getGroupName())
          || AppConfigSupport.STORAGE_SENSITIVE_KEYS.contains(row.getConfigKey())) {
        sensitive = true;
      }
    }
    // 2. 敏感键强制二次确认；非敏感键票据存在时也校验
    if (sensitive) {
      reauthSupport.require(operator);
    } else {
      reauthSupport.validateIfPresent(operator);
    }
    // 3. 逐键更新（仅更新值与更新人）
    for (var item : req.getItems()) {
      SysConfig patch = new SysConfig();
      patch.setConfigValue(item.getConfigValue().trim());
      patch.setUpdatedBy(operator);
      configMapper.update(
          patch,
          new LambdaQueryWrapper<SysConfig>()
              .eq(SysConfig::getConfigKey, item.getConfigKey().trim()));
    }
    // 4. 推进配置代际，读侧立刻回源
    appConfig.invalidate();
  }

  private ConfigItem toItem(SysConfig row) {
    ConfigItem item = new ConfigItem();
    item.setId(String.valueOf(row.getId()));
    item.setConfigKey(row.getConfigKey());
    item.setConfigValue(row.getConfigValue());
    item.setValueType(row.getValueType());
    item.setGroupName(row.getGroupName());
    item.setRemark(row.getRemark());
    item.setStatus(String.valueOf(row.getStatus()));
    item.setCreatedBy(String.valueOf(row.getCreatedBy()));
    item.setUpdatedBy(String.valueOf(row.getUpdatedBy()));
    item.setCreatedAt(DateText.format(row.getCreatedAt()));
    item.setUpdatedAt(DateText.format(row.getUpdatedAt()));
    return item;
  }
}
