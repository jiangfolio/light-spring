package io.github.jiangbyte.light.portal.cases.config.service;

import io.github.jiangbyte.light.portal.domain.config.model.entity.ConfigEntity;

import java.util.List;

/**
 * 门户公开配置用例契约。
 */
public interface IConfigPublicCase {

    /**
     * 按白名单顺序返回启用中的公开配置（缺失项跳过）。
     */
    List<ConfigEntity> listPublic();
}
