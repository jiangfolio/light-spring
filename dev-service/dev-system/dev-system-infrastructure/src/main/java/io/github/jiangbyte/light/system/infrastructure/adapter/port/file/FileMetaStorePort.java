package io.github.jiangbyte.light.system.infrastructure.adapter.port.file;

import io.github.jiangbyte.light.system.domain.file.model.FileMeta;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IFileMetaStorePort;
import io.github.jiangbyte.light.system.infrastructure.support.FileMetaStore;

import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 文件元数据存储端口实现。
 */
@Component
@RequiredArgsConstructor
public class FileMetaStorePort implements IFileMetaStorePort {

    private final FileMetaStore store;

    @Override
    public void save(FileMeta meta) {
        store.save(meta);
    }

    @Override
    public Optional<FileMeta> find(String objectKey) {
        return store.find(objectKey);
    }
}
