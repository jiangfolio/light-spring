package io.github.jiangbyte.light.portal.modular.dict.convert;

import io.github.jiangbyte.light.common.convert.NumberStringConvert;
import io.github.jiangbyte.light.portal.modular.dict.dto.DictByCodeItem;
import io.github.jiangbyte.light.portal.modular.dict.entity.SysDict;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * 门户字典选项转换。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface DictPublicConvert {

    /**
     * 字典项 → 精简选项（sort 空则 "0"）。
     */
    @Mapping(
            target = "sort",
            expression = "java(String.valueOf(row.getSort() == null ? 0 : row.getSort()))")
    DictByCodeItem toItem(SysDict row);
}
