package io.github.jiangbyte.light.system.modular.notice.convert;

import io.github.jiangbyte.light.common.convert.NumberStringConvert;
import io.github.jiangbyte.light.system.modular.notice.dto.NoticeDtos.NoticeInfo;
import io.github.jiangbyte.light.system.modular.notice.entity.SysNotice;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/** 通知公告实体 → 出站 DTO。 */
@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    uses = NumberStringConvert.class)
public interface NoticeConvert {

  /** 公告详情/列表行。 */
  NoticeInfo toInfo(SysNotice notice);
}
