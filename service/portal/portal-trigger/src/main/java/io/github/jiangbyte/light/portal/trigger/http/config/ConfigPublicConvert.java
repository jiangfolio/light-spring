package io.github.jiangbyte.light.portal.trigger.http.config;

import io.github.jiangbyte.light.portal.api.config.dto.ConfigPublicItem;
import io.github.jiangbyte.light.portal.domain.config.model.entity.ConfigEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 公开配置条目转换（Entity→DTO，位于入站适配层）。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ConfigPublicConvert {

    ConfigPublicItem toItem(ConfigEntity row);
}
