package io.github.jiangbyte.light.system.cases.config.service;

import io.github.jiangbyte.light.system.api.config.param.ConfigDetailParam;
import io.github.jiangbyte.light.system.api.config.result.ConfigResult;
import io.github.jiangbyte.light.system.api.config.param.ConfigPageParam;
import io.github.jiangbyte.light.system.api.config.result.ConfigPublicResult;
import io.github.jiangbyte.light.system.api.config.param.ConfigUpdateParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 系统配置管理用例契约。
 */
public interface IConfigManageCase {

    /**
     * 配置详情（id / config_key 至少一个，id 优先）。
     */
    ConfigResult detail(ConfigDetailParam query);

    /**
     * 通用配置分页：默认排除已有专属管理页的分组（安全组 + storage）； group_name 仅允许点名 storage 等非安全分组。
     */
    Page<ConfigResult> page(Page<?> page, ConfigPageParam query);

    /**
     * 公开配置白名单（无鉴权端点，仅返回硬编码白名单键）。
     */
    ConfigPublicResult publicConfigs();

    /**
     * 批量更新配置：按键定位；安全分组拒绝（走专用接口）；存储安全字段需二次确认。
     */
    void update(ConfigUpdateParam req);
}
