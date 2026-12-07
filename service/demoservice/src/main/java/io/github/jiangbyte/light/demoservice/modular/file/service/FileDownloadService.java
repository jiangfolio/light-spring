package io.github.jiangbyte.light.demoservice.modular.file.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.storage.LocalObjectStorage;
import io.github.jiangbyte.light.demoservice.modular.file.model.FileMeta;
import io.github.jiangbyte.light.demoservice.modular.file.model.FileMetaStore;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/** 文件流式下载：download（附件形态）与 public（内联形态）共用，不走向应 JSON 包络。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileDownloadService {

  /** 缺省二进制流类型 */
  private static final MediaType DEFAULT_CONTENT_TYPE = MediaType.APPLICATION_OCTET_STREAM;

  private final LocalObjectStorage storage;
  private final FileMetaStore metaStore;

  /**
   * 流式返回对象内容。
   *
   * @param attachment true 附件下载（application/octet-stream + attachment）；false 内联展示（按元信息
   *     Content-Type）
   */
  public ResponseEntity<Resource> stream(String key, boolean attachment) {
    // 1. 校验 key 非空并解析物理路径，对象缺失/为目录按 404 业务码返回
    if (StrUtil.isBlank(key)) {
      throw BizException.badRequest("key 不能为空");
    }
    Path path = storage.resolveObject(key);
    if (!Files.isRegularFile(path)) {
      throw BizException.of(404, "文件不存在");
    }
    // 2. 依据下载语义决定内容类型与 Content-Disposition
    long size;
    try {
      size = Files.size(path);
    } catch (IOException ex) {
      log.error("读取文件大小失败, key={}", key, ex);
      throw BizException.system("读取文件失败");
    }
    MediaType contentType = attachment ? DEFAULT_CONTENT_TYPE : resolveContentType(key);
    ContentDisposition disposition =
        (attachment ? ContentDisposition.attachment() : ContentDisposition.inline())
            .filename(resolveFilename(key), StandardCharsets.UTF_8)
            .build();
    // 3. 以文件资源流式返回，避免整包载入内存
    return ResponseEntity.ok()
        .contentType(contentType)
        .contentLength(size)
        .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
        .body(new FileSystemResource(path));
  }

  /** 解析展示用 Content-Type：优先取完成上传时记录的元信息，非法值回落为二进制流。 */
  private MediaType resolveContentType(String key) {
    String contentType = metaStore.find(key).map(FileMeta::getContentType).orElse(null);
    if (StrUtil.isBlank(contentType)) {
      return DEFAULT_CONTENT_TYPE;
    }
    try {
      return MediaType.parseMediaType(contentType);
    } catch (Exception ex) {
      // 非法 Content-Type 不阻断下载，回落为二进制流
      return DEFAULT_CONTENT_TYPE;
    }
  }

  /** 解析展示文件名（取 key 最后一段，空段兜底为 file）。 */
  private String resolveFilename(String key) {
    String name = StrUtil.subAfter(key, '/', true);
    return StrUtil.isBlank(name) ? "file" : name;
  }
}
