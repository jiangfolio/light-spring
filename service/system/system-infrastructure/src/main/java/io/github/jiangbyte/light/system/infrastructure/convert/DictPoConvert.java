package io.github.jiangbyte.light.system.infrastructure.convert;

import io.github.jiangbyte.light.system.domain.dict.model.entity.DictEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.dict.po.SysDict;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 字典 PO ↔ 领域实体。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface DictPoConvert {

    DictEntity toEntity(SysDict po);

    SysDict toPo(DictEntity entity);
}
