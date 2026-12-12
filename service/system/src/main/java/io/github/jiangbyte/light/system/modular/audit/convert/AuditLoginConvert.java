package io.github.jiangbyte.light.system.modular.audit.convert;

import io.github.jiangbyte.light.common.convert.NumberStringConvert;
import io.github.jiangbyte.light.system.core.support.AuditSupport;
import io.github.jiangbyte.light.system.modular.audit.dto.AuditLoginItem;
import io.github.jiangbyte.light.system.modular.audit.entity.SysLoginLog;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

/**
 * 登录审计实体 → 出站 DTO。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface AuditLoginConvert {

    /**
     * 登录日志列表/导出行。
     */
    @Mapping(target = "resultName", ignore = true)
    AuditLoginItem toItem(SysLoginLog row);

    /**
     * 补齐结果中文名。
     */
    @AfterMapping
    default void fillResultName(SysLoginLog row, @MappingTarget AuditLoginItem item) {
        item.setResultName(AuditSupport.resultName(row.getResult()));
    }
}
