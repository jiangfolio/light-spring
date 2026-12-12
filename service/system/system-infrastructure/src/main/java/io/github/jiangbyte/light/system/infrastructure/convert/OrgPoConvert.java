package io.github.jiangbyte.light.system.infrastructure.convert;

import io.github.jiangbyte.light.system.domain.org.model.entity.OrgEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.org.po.SysOrg;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 组织 PO ↔ 领域实体。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrgPoConvert {

    OrgEntity toEntity(SysOrg po);

    SysOrg toPo(OrgEntity entity);
}
