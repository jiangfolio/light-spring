package io.github.jiangbyte.light.system.infrastructure.convert;

import io.github.jiangbyte.light.system.domain.file.model.entity.BizFileEntity;
import io.github.jiangbyte.light.system.domain.file.model.entity.SysFileEntity;
import io.github.jiangbyte.light.system.domain.file.model.entity.SysFileUploadEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.file.po.BizFile;
import io.github.jiangbyte.light.system.infrastructure.dao.file.po.SysFile;
import io.github.jiangbyte.light.system.infrastructure.dao.file.po.SysFileUpload;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 文件 PO ↔ 领域实体转换。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FilePoConvert {

    SysFileEntity toEntity(SysFile po);

    SysFile toPo(SysFileEntity entity);

    BizFileEntity toEntity(BizFile po);

    BizFile toPo(BizFileEntity entity);

    SysFileUploadEntity toEntity(SysFileUpload po);

    SysFileUpload toPo(SysFileUploadEntity entity);
}
