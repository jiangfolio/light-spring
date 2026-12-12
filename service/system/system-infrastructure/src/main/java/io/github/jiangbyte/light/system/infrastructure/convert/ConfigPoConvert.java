package io.github.jiangbyte.light.system.infrastructure.convert;

import io.github.jiangbyte.light.system.domain.config.model.entity.ConfigEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.config.po.SysConfig;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 系统配置 PO ↔ 领域实体。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ConfigPoConvert {

    ConfigEntity toEntity(SysConfig po);

    SysConfig toPo(ConfigEntity entity);
}
