package io.github.jiangbyte.light.system.cases.audit.convert;

import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginItem;
import io.github.jiangbyte.light.system.domain.audit.model.entity.LoginLogEntity;
import io.github.jiangbyte.light.system.domain.audit.model.valobj.AuditResultNames;
import io.github.jiangbyte.light.types.convert.NumberStringConvert;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

/**
 * 登录审计领域实体 → 出站 DTO。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface AuditLoginConvert {

    @Mapping(target = "resultName", ignore = true)
    AuditLoginItem toItem(LoginLogEntity row);

    @AfterMapping
    default void fillResultName(LoginLogEntity row, @MappingTarget AuditLoginItem item) {
        item.setResultName(AuditResultNames.name(row.getResult()));
    }
}
