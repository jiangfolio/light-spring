package io.github.jiangbyte.light.system.modular.config.convert;

import io.github.jiangbyte.light.common.convert.NumberStringConvert;
import io.github.jiangbyte.light.system.modular.config.dto.ConfigDtos.ConfigItem;
import io.github.jiangbyte.light.system.modular.config.dto.ConfigDtos.ConfigPublicItem;
import io.github.jiangbyte.light.system.modular.config.entity.SysConfig;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/** 系统配置实体 → 出站 DTO。 */
@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    uses = NumberStringConvert.class)
public interface ConfigConvert {

  /** 配置列表/详情行。 */
  ConfigItem toItem(SysConfig row);

  /** 公开白名单条目（无 id / 审计字段）。 */
  ConfigPublicItem toPublicItem(SysConfig row);
}
