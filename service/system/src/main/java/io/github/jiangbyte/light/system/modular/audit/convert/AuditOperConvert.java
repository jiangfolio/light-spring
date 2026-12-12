package io.github.jiangbyte.light.system.modular.audit.convert;

import io.github.jiangbyte.light.common.convert.NumberStringConvert;
import io.github.jiangbyte.light.system.core.support.AuditSupport;
import io.github.jiangbyte.light.system.modular.audit.dto.AuditOperItem;
import io.github.jiangbyte.light.system.modular.audit.entity.SysOperLog;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

/**
 * 操作审计实体 → 出站 DTO。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface AuditOperConvert {

    /**
     * 操作日志列表/导出行。
     */
    @Mapping(target = "resultName", ignore = true)
    AuditOperItem toItem(SysOperLog row);

    /**
     * 补齐结果中文名。
     */
    @AfterMapping
    default void fillResultName(SysOperLog row, @MappingTarget AuditOperItem item) {
        item.setResultName(AuditSupport.resultName(row.getResult()));
    }
}
