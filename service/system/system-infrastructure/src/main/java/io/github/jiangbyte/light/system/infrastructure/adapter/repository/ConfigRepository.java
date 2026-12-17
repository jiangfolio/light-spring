package io.github.jiangbyte.light.system.infrastructure.adapter.repository;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.system.domain.config.adapter.repository.IConfigRepository;
import io.github.jiangbyte.light.system.domain.config.model.entity.ConfigEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.config.SysConfigMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.config.po.SysConfig;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 系统配置仓储实现：MyBatis-Plus 落地 + PO↔Entity 转换。
 */
@Repository
@RequiredArgsConstructor
public class ConfigRepository implements IConfigRepository {

    private static final int CHUNK = 500;

    private final SysConfigMapper mapper;

    @Override
    public long save(ConfigEntity config) {
        SysConfig po = BeanUtil.toBean(config, SysConfig.class);
        mapper.insert(po);
        return po.getId();
    }

    @Override
    public void update(ConfigEntity config) {
        mapper.updateById(BeanUtil.toBean(config, SysConfig.class));
    }

    @Override
    public void updateValue(long id, String configValue, long operator) {
        SysConfig patch = new SysConfig();
        patch.setId(id);
        patch.setConfigValue(configValue);
        patch.setUpdatedBy(operator);
        mapper.updateById(patch);
    }

    @Override
    public ConfigEntity findById(long id) {
        SysConfig po = mapper.selectById(id);
        return po == null ? null : BeanUtil.toBean(po, ConfigEntity.class);
    }

    @Override
    public ConfigEntity findByKey(String configKey) {
        SysConfig po =
                mapper.selectOne(
                        new LambdaQueryWrapper<SysConfig>()
                                .eq(SysConfig::getConfigKey, configKey));
        return po == null ? null : BeanUtil.toBean(po, ConfigEntity.class);
    }

    @Override
    public List<ConfigEntity> findByKeys(List<String> configKeys) {
        List<ConfigEntity> result = new ArrayList<>();
        if (configKeys == null || configKeys.isEmpty()) {
            return result;
        }
        for (int i = 0; i < configKeys.size(); i += CHUNK) {
            List<String> chunk =
                    configKeys.subList(i, Math.min(i + CHUNK, configKeys.size()));
            mapper.selectList(
                            new LambdaQueryWrapper<SysConfig>()
                                    .in(SysConfig::getConfigKey, chunk))
                    .forEach(po -> result.add(BeanUtil.toBean(po, ConfigEntity.class)));
        }
        return result;
    }

    @Override
    public PageResult<ConfigEntity> pageInGroups(
            long page,
            long pageSize,
            Collection<String> groupNames,
            String configKey,
            Integer status) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        if (groupNames != null && !groupNames.isEmpty()) {
            wrapper.in(SysConfig::getGroupName, groupNames);
        }
        applyFilters(wrapper, configKey, status);
        return page(wrapper, page, pageSize);
    }

    @Override
    public PageResult<ConfigEntity> pageExcludingGroups(
            long page,
            long pageSize,
            Collection<String> excludeGroupNames,
            String configKey,
            Integer status) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        if (excludeGroupNames != null && !excludeGroupNames.isEmpty()) {
            wrapper.notIn(SysConfig::getGroupName, excludeGroupNames);
        }
        applyFilters(wrapper, configKey, status);
        return page(wrapper, page, pageSize);
    }

    private void applyFilters(
            LambdaQueryWrapper<SysConfig> wrapper, String configKey, Integer status) {
        wrapper.like(StrUtil.isNotBlank(configKey), SysConfig::getConfigKey, configKey)
                .eq(status != null, SysConfig::getStatus, status)
                .orderByAsc(SysConfig::getId);
    }

    private PageResult<ConfigEntity> page(
            LambdaQueryWrapper<SysConfig> wrapper, long page, long pageSize) {
        Page<SysConfig> result = mapper.selectPage(new Page<>(page, pageSize), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(po -> BeanUtil.toBean(po, ConfigEntity.class)).toList(),
                page,
                pageSize,
                result.getTotal());
    }
}
