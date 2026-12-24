package io.github.jiangbyte.light.system.domain.shared.adapter.port;

import io.github.jiangbyte.light.system.domain.file.model.FileMeta;

import java.util.Optional;

/**
 * 文件元数据存储端口（头像/文件元信息）。
 */
public interface IFileMetaStorePort {

    void save(FileMeta meta);

    Optional<FileMeta> find(String objectKey);
}
