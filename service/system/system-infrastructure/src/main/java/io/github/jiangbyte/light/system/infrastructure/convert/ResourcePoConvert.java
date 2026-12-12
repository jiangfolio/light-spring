package io.github.jiangbyte.light.system.infrastructure.convert;

import io.github.jiangbyte.light.system.domain.resource.model.entity.ResourceEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.resource.po.SysResource;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 资源 PO ↔ 领域实体。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ResourcePoConvert {

    ResourceEntity toEntity(SysResource po);

    SysResource toPo(ResourceEntity entity);
}
