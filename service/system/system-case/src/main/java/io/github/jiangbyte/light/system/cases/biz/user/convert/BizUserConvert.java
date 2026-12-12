package io.github.jiangbyte.light.system.cases.biz.user.convert;

import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserItem;
import io.github.jiangbyte.light.system.domain.biz.user.model.entity.BizUserEntity;
import io.github.jiangbyte.light.types.convert.NumberStringConvert;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 领域实体 → 出站 DTO。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface BizUserConvert {

    BizUserItem toItem(BizUserEntity user);
}
