package io.github.jiangbyte.light.portal.trigger.http.dict;

import io.github.jiangbyte.light.portal.api.dict.dto.DictByCodeItem;
import io.github.jiangbyte.light.portal.domain.dict.model.entity.DictEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * 字典选项转换（Entity→DTO，位于入站适配层）。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface DictPublicConvert {

    /**
     * 字典项 → 精简选项（sort 空则 "0"）。
     */
    @Mapping(
            target = "sort",
            expression = "java(String.valueOf(row.getSort() == null ? 0 : row.getSort()))")
    DictByCodeItem toItem(DictEntity row);
}
