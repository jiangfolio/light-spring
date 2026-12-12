package io.github.jiangbyte.light.system.cases.audit.convert;

import io.github.jiangbyte.light.system.api.audit.dto.AuditOperItem;
import io.github.jiangbyte.light.system.domain.audit.model.entity.OperLogEntity;
import io.github.jiangbyte.light.system.domain.audit.model.valobj.AuditResultNames;
import io.github.jiangbyte.light.types.convert.NumberStringConvert;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

/**
 * 操作审计领域实体 → 出站 DTO。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface AuditOperConvert {

    @Mapping(target = "resultName", ignore = true)
    AuditOperItem toItem(OperLogEntity row);

    @AfterMapping
    default void fillResultName(OperLogEntity row, @MappingTarget AuditOperItem item) {
        item.setResultName(AuditResultNames.name(row.getResult()));
    }
}
