package io.github.jiangbyte.light.system.infrastructure.convert;

import io.github.jiangbyte.light.system.domain.user.model.entity.PasswordHistoryEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.SysPasswordHistory;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 密码历史 PO ↔ 领域实体。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserPasswordHistoryPoConvert {

    PasswordHistoryEntity toEntity(SysPasswordHistory po);

    SysPasswordHistory toPo(PasswordHistoryEntity entity);
}
