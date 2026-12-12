package io.github.jiangbyte.light.system.infrastructure.support;

import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.system.domain.file.model.FileMeta;
import io.github.jiangbyte.light.infrastructure.storage.StorageManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/**
 * 对象元信息 sidecar 存取：完成分片上传时写入，head/public 时读取。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FileMetaStore {

    /**
     * 元信息文件统一存放在存储根下 .meta 前缀，避免与业务对象 key 混淆
     */
    private static final String META_PREFIX = ".meta/";

    private final StorageManager storageManager;
    private final ObjectMapper objectMapper;

    /**
     * 保存对象元信息（覆盖写）。
     */
    public void save(FileMeta meta) {
        // 1. 序列化为 JSON 后经存储层写入 sidecar 路径（路径安全由存储层校验）
        try {
            byte[] json = objectMapper.writeValueAsBytes(meta);
            storageManager.store().putBytes(metaKey(meta.getKey()), json);
        } catch (Exception ex) {
            log.error("写入文件元信息失败, key={}", meta.getKey(), ex);
            throw BizException.system("写入文件元信息失败");
        }
    }

    /**
     * 读取对象元信息；sidecar 不存在时返回 empty，由调用方按普通对象兜底计算。
     */
    public Optional<FileMeta> find(String objectKey) {
        // 1. sidecar 缺失属于正常场景（非分片上传对象），直接返回 empty
        Path path = storageManager.store().resolveObject(metaKey(objectKey));
        if (!Files.exists(path)) {
            return Optional.empty();
        }
        // 2. 反序列化失败按系统错误处理，避免把损坏数据当有效元信息
        try {
            return Optional.of(objectMapper.readValue(path.toFile(), FileMeta.class));
        } catch (Exception ex) {
            log.error("读取文件元信息失败, key={}", objectKey, ex);
            throw BizException.system("读取文件元信息失败");
        }
    }

    /**
     * 计算对象 key 对应的元信息文件 key。
     */
    private String metaKey(String objectKey) {
        return META_PREFIX + objectKey + ".json";
    }
}
