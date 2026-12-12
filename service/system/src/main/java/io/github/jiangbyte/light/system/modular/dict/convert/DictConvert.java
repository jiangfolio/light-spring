package io.github.jiangbyte.light.system.modular.dict.convert;

import io.github.jiangbyte.light.common.convert.NumberStringConvert;
import io.github.jiangbyte.light.system.modular.dict.dto.DictInfo;
import io.github.jiangbyte.light.system.modular.dict.entity.SysDict;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 字典实体 → 出站 DTO（类型与项共用）。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface DictConvert {

    /**
     * 字典类型/项列表与详情行。
     */
    DictInfo toInfo(SysDict row);
}
