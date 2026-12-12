package io.github.jiangbyte.light.portal.modular.config.convert;

import io.github.jiangbyte.light.portal.modular.config.dto.ConfigPublicItem;
import io.github.jiangbyte.light.portal.modular.config.entity.SysConfig;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 公开配置条目转换。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ConfigPublicConvert {

    /**
     * SysConfig → 公开白名单条目（仅 key/value）。
     */
    ConfigPublicItem toItem(SysConfig row);
}
