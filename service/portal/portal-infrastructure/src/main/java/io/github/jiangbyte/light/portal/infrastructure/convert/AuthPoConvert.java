package io.github.jiangbyte.light.portal.infrastructure.convert;

import io.github.jiangbyte.light.portal.domain.auth.model.entity.AuthUserEntity;
import io.github.jiangbyte.light.portal.domain.auth.model.entity.PasswordHistoryEntity;
import io.github.jiangbyte.light.portal.infrastructure.dao.biz.user.po.BizPasswordHistory;
import io.github.jiangbyte.light.portal.infrastructure.dao.biz.user.po.BizUser;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 认证用户 / 密码历史 PO ↔ 领域实体。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AuthPoConvert {

    AuthUserEntity toEntity(BizUser po);

    BizUser toPo(AuthUserEntity entity);

    PasswordHistoryEntity toHistoryEntity(BizPasswordHistory po);

    BizPasswordHistory toHistoryPo(PasswordHistoryEntity entity);
}
