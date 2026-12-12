package io.github.jiangbyte.light.system.trigger.http.notice;

import io.github.jiangbyte.light.system.api.notice.dto.NoticeInfo;
import io.github.jiangbyte.light.system.domain.notice.model.entity.NoticeEntity;
import io.github.jiangbyte.light.types.convert.NumberStringConvert;
import io.github.jiangbyte.light.types.page.PageResult;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * 公告领域实体 → 出站 DTO（入站适配层转换）。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface NoticeConvert {

    NoticeInfo toInfo(NoticeEntity notice);

    /**
     * 已发布视图：操作人固定空串（领域层已屏蔽操作人 ID）。
     */
    @Mapping(target = "createdBy", constant = "")
    @Mapping(target = "updatedBy", constant = "")
    NoticeInfo toPublishedInfo(NoticeEntity notice);

    /**
     * 管理端分页响应装配。
     */
    default PageResult<NoticeInfo> toInfoPage(PageResult<NoticeEntity> source) {
        return PageResult.of(
                source.getItems().stream().map(this::toInfo).toList(),
                Long.parseLong(source.getPage()),
                Long.parseLong(source.getPageSize()),
                Long.parseLong(source.getTotal()));
    }

    /**
     * 已发布分页响应装配。
     */
    default PageResult<NoticeInfo> toPublishedInfoPage(PageResult<NoticeEntity> source) {
        return PageResult.of(
                source.getItems().stream().map(this::toPublishedInfo).toList(),
                Long.parseLong(source.getPage()),
                Long.parseLong(source.getPageSize()),
                Long.parseLong(source.getTotal()));
    }
}
