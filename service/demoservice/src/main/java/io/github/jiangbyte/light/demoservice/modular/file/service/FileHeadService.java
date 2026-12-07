package io.github.jiangbyte.light.demoservice.modular.file.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.storage.LocalObjectStorage;
import io.github.jiangbyte.light.demoservice.core.config.StorageConfig;
import io.github.jiangbyte.light.demoservice.modular.file.dto.FileHeadResp;
import io.github.jiangbyte.light.demoservice.modular.file.model.FileMeta;
import io.github.jiangbyte.light.demoservice.modular.file.model.FileMetaStore;
import io.github.jiangbyte.light.demoservice.modular.file.model.FileUrls;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** 文件元信息查询。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileHeadService {

  private final LocalObjectStorage storage;
  private final FileMetaStore metaStore;
  private final StorageConfig storageConfig;

  /** 查询文件元信息。 */
  public FileHeadResp head(String key) {
    // 1. 校验 key 非空；路径安全（穿越、非法字符）由存储层 resolveObject 统一兜底
    if (StrUtil.isBlank(key)) {
      throw BizException.badRequest("key 不能为空");
    }
    // 2. 对象必须真实存在，缺失按 404 业务码返回
    if (!storage.exists(key)) {
      throw BizException.of(404, "文件不存在");
    }
    // 3. 优先读取完成上传时落盘的 sidecar 元信息；无 sidecar 时按单分片对象实时计算
    FileHeadResp resp = new FileHeadResp();
    resp.setKey(key);
    Optional<FileMeta> metaOpt = metaStore.find(key);
    if (metaOpt.isPresent()) {
      FileMeta meta = metaOpt.get();
      resp.setSize(String.valueOf(meta.getSize()));
      resp.setMerkleSha256(meta.getMerkleSha256());
      resp.setChunkCount(String.valueOf(meta.getChunkCount()));
    } else {
      resp.setSize(String.valueOf(storage.size(key)));
      resp.setMerkleSha256(wholeSha256(key));
      resp.setChunkCount("1");
    }
    // 4. 拼接公开访问 URL（本服务 access_mode 固定为 public）
    // 公开 URL 相对路径（对齐 gozero SignLocalURL / AssemblePublicURL 形态）
    resp.setPublicUrl(FileUrls.publicUrl("", key));
    return resp;
  }

  /** 流式计算整个对象内容的 SHA-256（无 sidecar 时的兜底口径，单片即整体摘要）。 */
  private String wholeSha256(String key) {
    Path path = storage.resolveObject(key);
    try (InputStream in = Files.newInputStream(path)) {
      return DigestUtil.sha256Hex(in);
    } catch (IOException ex) {
      log.error("计算文件 SHA-256 失败, key={}", key, ex);
      throw BizException.system("计算文件摘要失败");
    }
  }
}
