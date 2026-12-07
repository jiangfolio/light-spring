package io.github.jiangbyte.light.system.modular.config.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.system.core.support.AppConfigSupport;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.util.IdUtil;
import io.github.jiangbyte.light.common.page.PageQuery;
import io.github.jiangbyte.light.system.core.support.ReauthSupport;
import io.github.jiangbyte.light.system.modular.config.convert.ConfigConvert;
import io.github.jiangbyte.light.system.modular.config.dto.ConfigDtos.ConfigItem;
import io.github.jiangbyte.light.system.modular.config.dto.ConfigDtos.ConfigUpdateReq;
import io.github.jiangbyte.light.system.modular.config.dto.ConfigDtos.SecurityConfigPageQuery;
import io.github.jiangbyte.light.system.modular.config.entity.SysConfig;
import io.github.jiangbyte.light.system.modular.config.mapper.SysConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 网络安全策略配置：仅暴露 auth/captcha/otp/audit/ratelimit 分组。 */
@Service
@RequiredArgsConstructor
public class SecurityConfigService {

  private final SysConfigMapper configMapper;
  private final AppConfigSupport appConfig;
  private final ReauthSupport reauthSupport;
  private final ConfigConvert configConvert;

  /** 安全配置分页：仅查安全分组。 */
  public PageResult<ConfigItem> page(SecurityConfigPageQuery query) {
    // 1. 解析分页参数
    var page = PageQuery.of(query.getPage(), query.getPage_size());
    // 2. 仅查安全分组
    LambdaQueryWrapper<SysConfig> wrapper =
        new LambdaQueryWrapper<SysConfig>()
            .in(SysConfig::getGroupName, AppConfigSupport.SECURITY_GROUPS)
            .like(
                StrUtil.isNotBlank(query.getConfig_key()),
                SysConfig::getConfigKey,
                query.getConfig_key())
            .eq(
                StrUtil.isNotBlank(query.getStatus()),
                SysConfig::getStatus,
                IdUtil.toInt(query.getStatus(), "status", 1))
            .orderByAsc(SysConfig::getId);
    Page<SysConfig> result =
        configMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
    return PageResult.of(
        result.getRecords().stream().map(configConvert::toItem).toList(),
        page.page(),
        page.pageSize(),
        result.getTotal());
  }

  /** 安全配置更新：需二次确认；键必须属于安全分组。 */
  @Transactional(rollbackFor = Exception.class)
  public void update(ConfigUpdateReq req) {
    long operator = CurrentUser.userId();
    // 1. 二次确认票据（一次性）
    reauthSupport.require(operator);
    // 2. 逐键校验存在且属于安全分组
    for (var item : req.getItems()) {
      SysConfig row =
          configMapper.selectOne(
              new LambdaQueryWrapper<SysConfig>()
                  .eq(SysConfig::getConfigKey, item.getConfigKey().trim()));
      if (row == null) {
        throw BizException.badRequest("配置不存在：" + item.getConfigKey());
      }
      if (!appConfig.isSecurityGroup(row.getGroupName())) {
        throw BizException.badRequest("仅允许更新安全策略配置");
      }
    }
    // 3. 逐键更新值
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
}
