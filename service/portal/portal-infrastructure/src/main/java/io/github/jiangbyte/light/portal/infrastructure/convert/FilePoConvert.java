package io.github.jiangbyte.light.portal.infrastructure.convert;

import io.github.jiangbyte.light.portal.domain.file.model.entity.BizFileEntity;
import io.github.jiangbyte.light.portal.domain.file.model.entity.BizFileUploadEntity;
import io.github.jiangbyte.light.portal.infrastructure.dao.file.po.BizFile;
import io.github.jiangbyte.light.portal.infrastructure.dao.file.po.BizFileUpload;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 文件 PO ↔ 领域实体转换。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FilePoConvert {

    BizFileEntity toEntity(BizFile po);

    BizFile toPo(BizFileEntity entity);

    BizFileUploadEntity toEntity(BizFileUpload po);

    BizFileUpload toPo(BizFileUploadEntity entity);
}
