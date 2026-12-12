package io.github.jiangbyte.light.system.infrastructure.convert;

import io.github.jiangbyte.light.system.domain.biz.user.model.entity.BizUserEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.biz.user.po.BizUser;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * PO ↔ 领域实体转换。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BizUserPoConvert {

    BizUserEntity toEntity(BizUser po);

    BizUser toPo(BizUserEntity entity);
}
