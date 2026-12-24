package io.github.jiangbyte.light.portal.domain.config.service;

import io.github.jiangbyte.light.portal.domain.config.model.entity.ConfigEntity;

import java.util.List;

/**
 * 配置领域服务契约：公开白名单与稳定排序。
 */
public interface IConfigService {

    /** 按白名单顺序返回启用中的公开配置（缺失项跳过）。 */
    List<ConfigEntity> listPublic();
}
