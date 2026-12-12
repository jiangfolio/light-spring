package io.github.jiangbyte.light.portal.cases.audit.convert;

import io.github.jiangbyte.light.portal.domain.audit.model.entity.AuditOutboxEntity;
import io.github.jiangbyte.light.portal.domain.audit.model.entity.OperLogEntity;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * 审计外箱事件 → 操作审计实体（仅拷贝来源字段；结果/时间/耗时由调用方补齐）。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AuditOutboxConvert {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "username", source = "username")
    @Mapping(target = "module", source = "module")
    @Mapping(target = "action", source = "action")
    @Mapping(target = "method", source = "method")
    @Mapping(target = "path", source = "path")
    @Mapping(target = "reqBody", source = "reqBody")
    @Mapping(target = "ip", source = "ip")
    OperLogEntity toOperLog(AuditOutboxEntity event);
}
