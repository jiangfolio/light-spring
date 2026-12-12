package io.github.jiangbyte.light.portal.domain.config.adapter.repository;

import io.github.jiangbyte.light.portal.domain.config.model.entity.ConfigEntity;

import java.util.Collection;
import java.util.List;

/**
 * 系统配置仓储端口（门户只读）。
 */
public interface IConfigRepository {

    /** 按键集合批量读取启用中的配置。 */
    List<ConfigEntity> listEnabled(Collection<String> keys);
}
