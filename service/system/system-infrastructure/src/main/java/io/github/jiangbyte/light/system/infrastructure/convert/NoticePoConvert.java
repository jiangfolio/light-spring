package io.github.jiangbyte.light.system.infrastructure.convert;

import io.github.jiangbyte.light.system.domain.notice.model.entity.NoticeEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.notice.po.SysNotice;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 公告 PO ↔ 领域实体。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface NoticePoConvert {

    NoticeEntity toEntity(SysNotice po);

    SysNotice toPo(NoticeEntity entity);
}
