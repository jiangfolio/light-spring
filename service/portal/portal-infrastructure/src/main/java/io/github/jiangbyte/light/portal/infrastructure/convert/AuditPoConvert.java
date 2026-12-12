package io.github.jiangbyte.light.portal.infrastructure.convert;

import io.github.jiangbyte.light.portal.domain.audit.model.entity.AuditOutboxEntity;
import io.github.jiangbyte.light.portal.domain.audit.model.entity.LoginLogEntity;
import io.github.jiangbyte.light.portal.domain.audit.model.entity.OperLogEntity;
import io.github.jiangbyte.light.portal.infrastructure.dao.audit.po.SysAuditOutbox;
import io.github.jiangbyte.light.portal.infrastructure.dao.audit.po.SysLoginLog;
import io.github.jiangbyte.light.portal.infrastructure.dao.audit.po.SysOperLog;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 审计 PO ↔ 领域实体。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AuditPoConvert {

    LoginLogEntity toEntity(SysLoginLog po);

    SysLoginLog toPo(LoginLogEntity entity);

    OperLogEntity toEntity(SysOperLog po);

    SysOperLog toPo(OperLogEntity entity);

    AuditOutboxEntity toEntity(SysAuditOutbox po);

    SysAuditOutbox toPo(AuditOutboxEntity entity);
}
