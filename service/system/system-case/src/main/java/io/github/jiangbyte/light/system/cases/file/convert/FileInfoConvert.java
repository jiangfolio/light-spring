package io.github.jiangbyte.light.system.cases.file.convert;

import io.github.jiangbyte.light.infrastructure.storage.StorageManager;
import io.github.jiangbyte.light.system.api.file.dto.FileInfo;
import io.github.jiangbyte.light.system.domain.file.model.entity.BizFileEntity;
import io.github.jiangbyte.light.system.domain.file.model.entity.SysFileEntity;
import io.github.jiangbyte.light.types.convert.NumberStringConvert;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 文件领域实体 → 出站 DTO（sys / biz 同源字段）。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public abstract class FileInfoConvert {

    @Autowired
    protected StorageManager storageManager;

    /**
     * 系统文件 → FileInfo。
     */
    @Mapping(target = "source", constant = "sys")
    @Mapping(target = "url", ignore = true)
    @Mapping(
            target = "sizeBytes",
            expression = "java(String.valueOf(row.getSizeBytes() == null ? 0L : row.getSizeBytes()))")
    @Mapping(
            target = "chunkCount",
            expression = "java(String.valueOf(row.getChunkCount() == null ? 0 : row.getChunkCount()))")
    @Mapping(
            target = "bizId",
            expression = "java(String.valueOf(row.getBizId() == null ? 0L : row.getBizId()))")
    @Mapping(
            target = "createdBy",
            expression = "java(String.valueOf(row.getCreatedBy() == null ? 0L : row.getCreatedBy()))")
    @Mapping(
            target = "updatedBy",
            expression = "java(String.valueOf(row.getUpdatedBy() == null ? 0L : row.getUpdatedBy()))")
    @Mapping(
            target = "merkleSha256",
            expression = "java(cn.hutool.core.util.StrUtil.blankToDefault(row.getMerkleSha256(), \"\"))")
    @Mapping(
            target = "provider",
            expression = "java(cn.hutool.core.util.StrUtil.blankToDefault(row.getProvider(), \"\"))")
    @Mapping(
            target = "accessMode",
            expression =
                    "java(cn.hutool.core.util.StrUtil.blankToDefault(row.getAccessMode(), \"private\"))")
    @Mapping(
            target = "bizType",
            expression = "java(cn.hutool.core.util.StrUtil.blankToDefault(row.getBizType(), \"\"))")
    public abstract FileInfo toSysInfo(SysFileEntity row);

    /**
     * 业务文件 → FileInfo。
     */
    @Mapping(target = "source", constant = "biz")
    @Mapping(target = "url", ignore = true)
    @Mapping(
            target = "sizeBytes",
            expression = "java(String.valueOf(row.getSizeBytes() == null ? 0L : row.getSizeBytes()))")
    @Mapping(
            target = "chunkCount",
            expression = "java(String.valueOf(row.getChunkCount() == null ? 0 : row.getChunkCount()))")
    @Mapping(
            target = "bizId",
            expression = "java(String.valueOf(row.getBizId() == null ? 0L : row.getBizId()))")
    @Mapping(
            target = "createdBy",
            expression = "java(String.valueOf(row.getCreatedBy() == null ? 0L : row.getCreatedBy()))")
    @Mapping(
            target = "updatedBy",
            expression = "java(String.valueOf(row.getUpdatedBy() == null ? 0L : row.getUpdatedBy()))")
    @Mapping(
            target = "merkleSha256",
            expression = "java(cn.hutool.core.util.StrUtil.blankToDefault(row.getMerkleSha256(), \"\"))")
    @Mapping(
            target = "provider",
            expression = "java(cn.hutool.core.util.StrUtil.blankToDefault(row.getProvider(), \"\"))")
    @Mapping(
            target = "accessMode",
            expression =
                    "java(cn.hutool.core.util.StrUtil.blankToDefault(row.getAccessMode(), \"private\"))")
    @Mapping(
            target = "bizType",
            expression = "java(cn.hutool.core.util.StrUtil.blankToDefault(row.getBizType(), \"\"))")
    public abstract FileInfo toBizInfo(BizFileEntity row);

    /**
     * 组装系统文件公开 URL。
     */
    @AfterMapping
    protected void fillSysUrl(SysFileEntity row, @MappingTarget FileInfo info) {
        info.setUrl(storageManager.settings().assemblePublicUrl(row.getObjectKey()));
    }

    /**
     * 组装业务文件公开 URL。
     */
    @AfterMapping
    protected void fillBizUrl(BizFileEntity row, @MappingTarget FileInfo info) {
        info.setUrl(storageManager.settings().assemblePublicUrl(row.getObjectKey()));
    }
}
