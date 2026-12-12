package io.github.jiangbyte.light.portal.infrastructure.adapter.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.portal.domain.config.adapter.repository.IConfigRepository;
import io.github.jiangbyte.light.portal.domain.config.model.entity.ConfigEntity;
import io.github.jiangbyte.light.portal.infrastructure.convert.ConfigPoConvert;
import io.github.jiangbyte.light.portal.infrastructure.dao.config.SysConfigMapper;
import io.github.jiangbyte.light.portal.infrastructure.dao.config.po.SysConfig;

import java.util.Collection;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 系统配置仓储实现。
 */
@Repository
@RequiredArgsConstructor
public class ConfigRepository implements IConfigRepository {

    private final SysConfigMapper mapper;
    private final ConfigPoConvert convert;

    @Override
    public List<ConfigEntity> listEnabled(Collection<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return List.of();
        }
        return mapper
                .selectList(
                        new LambdaQueryWrapper<SysConfig>()
                                .in(SysConfig::getConfigKey, keys)
                                .eq(SysConfig::getStatus, 1))
                .stream()
                .map(convert::toEntity)
                .toList();
    }
}
