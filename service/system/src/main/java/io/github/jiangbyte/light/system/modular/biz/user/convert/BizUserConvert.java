package io.github.jiangbyte.light.system.modular.biz.user.convert;

import io.github.jiangbyte.light.common.convert.NumberStringConvert;
import io.github.jiangbyte.light.system.modular.biz.user.dto.BizUserDtos.BizUserItem;
import io.github.jiangbyte.light.system.modular.biz.user.entity.BizUser;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/** 门户用户实体 → 出站 DTO。 */
@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    uses = NumberStringConvert.class)
public interface BizUserConvert {

  /** 门户用户列表/详情行。 */
  BizUserItem toItem(BizUser user);
}
