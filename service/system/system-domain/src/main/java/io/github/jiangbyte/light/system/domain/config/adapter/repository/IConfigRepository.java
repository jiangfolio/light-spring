package io.github.jiangbyte.light.system.domain.config.adapter.repository;

import io.github.jiangbyte.light.system.domain.config.model.entity.ConfigEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.Collection;
import java.util.List;

/**
 * 系统配置仓储端口：领域只声明「要存什么/取什么」，实现落在 infrastructure。
 */
public interface IConfigRepository {

    /** 新增配置，返回自增主键。 */
    long save(ConfigEntity config);

    /** 按主键整行更新（null 字段不覆盖）。 */
    void update(ConfigEntity config);

    /** 按键更新配置值（含更新人）。 */
    void updateValue(long id, String configValue, long operator);

    ConfigEntity findById(long id);

    ConfigEntity findByKey(String configKey);

    /** 按键批量查询（分片）。 */
    List<ConfigEntity> findByKeys(List<String> configKeys);

    /** 分页查询指定分组内的配置。 */
    PageResult<ConfigEntity> pageInGroups(
            long page,
            long pageSize,
            Collection<String> groupNames,
            String configKey,
            Integer status);

    /** 分页查询排除指定分组后的配置。 */
    PageResult<ConfigEntity> pageExcludingGroups(
            long page,
            long pageSize,
            Collection<String> excludeGroupNames,
            String configKey,
            Integer status);
}
