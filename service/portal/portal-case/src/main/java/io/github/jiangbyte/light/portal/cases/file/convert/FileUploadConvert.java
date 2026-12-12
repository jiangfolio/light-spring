package io.github.jiangbyte.light.portal.cases.file.convert;

import io.github.jiangbyte.light.portal.domain.file.model.UploadSession;
import io.github.jiangbyte.light.portal.domain.file.model.entity.BizFileEntity;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

/**
 * 上传会话 → biz_file 元数据行（纯字段映射，尺寸/摘要/存储属性等由调用方补齐）。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FileUploadConvert {

    /**
     * 会话转实体（新建）：key→object_key，userId→创建/更新人。
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "objectKey", source = "key")
    @Mapping(target = "originalName", source = "originalName")
    @Mapping(target = "contentType", source = "contentType")
    @Mapping(target = "bizType", source = "bizType")
    @Mapping(target = "bizId", source = "bizId")
    @Mapping(target = "createdBy", source = "userId")
    @Mapping(target = "updatedBy", source = "userId")
    BizFileEntity fromSession(UploadSession session);

    /**
     * 会话覆盖已有实体：仅更新归属字段，其余由调用方补齐。
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "objectKey", source = "key")
    @Mapping(target = "originalName", source = "originalName")
    @Mapping(target = "contentType", source = "contentType")
    @Mapping(target = "bizType", source = "bizType")
    @Mapping(target = "bizId", source = "bizId")
    @Mapping(target = "updatedBy", source = "userId")
    void updateFromSession(UploadSession session, @MappingTarget BizFileEntity target);
}
