package io.github.jiangbyte.light.system.infrastructure.convert;

import io.github.jiangbyte.light.system.domain.audit.model.entity.AuditOutboxEntity;
import io.github.jiangbyte.light.system.domain.audit.model.entity.LoginLogEntity;
import io.github.jiangbyte.light.system.domain.audit.model.entity.OperLogEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.audit.po.SysAuditOutbox;
import io.github.jiangbyte.light.system.infrastructure.dao.audit.po.SysLoginLog;
import io.github.jiangbyte.light.system.infrastructure.dao.audit.po.SysOperLog;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 审计日志/外箱 PO ↔ 领域实体转换。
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
