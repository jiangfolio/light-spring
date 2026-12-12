package io.github.jiangbyte.light.portal.modular.audit.convert;

import io.github.jiangbyte.light.portal.modular.audit.entity.SysAuditOutbox;
import io.github.jiangbyte.light.portal.modular.audit.entity.SysOperLog;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * 审计外箱事件 → 操作审计行（仅拷贝来源字段；结果/时间/耗时由调用方补齐）。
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
    SysOperLog toOperLog(SysAuditOutbox event);
}
