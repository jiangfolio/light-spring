package io.github.jiangbyte.light.demoservice.modular.file.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.storage.LocalObjectStorage;
import io.github.jiangbyte.light.demoservice.core.config.StorageConfig;
import io.github.jiangbyte.light.demoservice.modular.file.dto.FilePutPartResp;
import io.github.jiangbyte.light.demoservice.modular.file.dto.FileUploadAbortReq;
import io.github.jiangbyte.light.demoservice.modular.file.dto.FileUploadCompletePart;
import io.github.jiangbyte.light.demoservice.modular.file.dto.FileUploadCompleteReq;
import io.github.jiangbyte.light.demoservice.modular.file.dto.FileUploadCompleteResp;
import io.github.jiangbyte.light.demoservice.modular.file.dto.FileUploadInitReq;
import io.github.jiangbyte.light.demoservice.modular.file.dto.FileUploadInitResp;
import io.github.jiangbyte.light.demoservice.modular.file.dto.FileUploadPartItem;
import io.github.jiangbyte.light.demoservice.modular.file.dto.FileUploadPartUrlReq;
import io.github.jiangbyte.light.demoservice.modular.file.dto.FileUploadPartUrlResp;
import io.github.jiangbyte.light.demoservice.modular.file.dto.FileUploadPartsResp;
import io.github.jiangbyte.light.demoservice.modular.file.model.FileMeta;
import io.github.jiangbyte.light.demoservice.modular.file.model.FileMetaStore;
import io.github.jiangbyte.light.demoservice.modular.file.model.FileUrls;
import io.github.jiangbyte.light.demoservice.modular.file.model.UploadSession;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

/**
 * 分片上传业务：会话与分片以文件形式落盘在存储根 .uploads/{uploadId}/ 下，重启不丢。 会话存在即视为上传中；abort/complete
 * 后删除会话目录，会话即作废（天然防重复提交）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileUploadService {

  /** 上传会话保留命名空间前缀（业务 key 不允许占用） */
  private static final String UPLOAD_PREFIX = ".uploads/";

  /** 正式分片文件后缀 */
  private static final String PART_SUFFIX = ".bin";

  /** 会话描述文件名 */
  private static final String SESSION_FILE = "session.json";

  /** 分片目录名 */
  private static final String PARTS_DIR = "parts";

  /** 签名分片 URL 默认有效期（秒） */
  private static final long PART_URL_TTL_SECONDS = 900;

  /** 存储提供方标识 */
  private static final String PROVIDER_LOCAL = "local";

  /** 对象访问模式：公开读 */
  private static final String ACCESS_MODE_PUBLIC = "public";

  /** 分片经由签名 URL 上传 */
  private static final String UPLOAD_VIA_SIGNED_URL = "signed_url";

  /** 缺省 Content-Type */
  private static final String DEFAULT_CONTENT_TYPE = "application/octet-stream";

  private final LocalObjectStorage storage;
  private final StorageConfig storageConfig;
  private final FileMetaStore metaStore;
  private final ObjectMapper objectMapper;

  /** complete 同进程互斥：仅辅助串行化；会话状态 CAS 以 session.json status 裁决 */
  private final ConcurrentHashMap<String, Object> completeLocks = new ConcurrentHashMap<>();

  /** 初始化分片上传。 */
  public FileUploadInitResp init(FileUploadInitReq req) {
    // 1. 校验 key：非空且不允许占用保留命名空间（隐藏前缀/路径穿越）
    String key = requireKey(req.getKey());
    // 2. 生成会话 ID 并组装会话描述（chunkSize/maxParts 取全局配置）
    String uploadId = UUID.randomUUID().toString().replace("-", "");
    UploadSession session = new UploadSession();
    session.setKey(key);
    session.setContentType(defaultContentType(req.getContentType()));
    session.setChunkSize(storageConfig.getChunkSize());
    session.setMaxParts(storageConfig.getMaxParts());
    session.setUploadVia(UPLOAD_VIA_SIGNED_URL);
    long nowEpoch = Instant.now().getEpochSecond();
    session.setCreatedAt(nowEpoch);
    session.setExpireAt(nowEpoch + storageConfig.getUploadExpireSeconds());
    session.setStatus(UploadSession.STATUS_UPLOADING);
    // 3. 会话落盘：.uploads/{uploadId}/session.json，重启后可继续分片与列表
    saveSession(uploadId, session);
    log.info("初始化分片上传, uploadId={}, key={}", uploadId, key);
    // 4. 组装初始化响应：local 存储、公开访问、签名 URL 上传方式
    FileUploadInitResp resp = new FileUploadInitResp();
    resp.setUploadId(uploadId);
    resp.setProvider(PROVIDER_LOCAL);
    resp.setAccessMode(ACCESS_MODE_PUBLIC);
    resp.setChunkSize(String.valueOf(session.getChunkSize()));
    resp.setMaxParts(String.valueOf(session.getMaxParts()));
    resp.setUploadVia(session.getUploadVia());
    resp.setPublicUrl(FileUrls.publicUrl("", key));
    return resp;
  }

  /** 取消分片上传：先 CAS 抢状态再清理分片目录。 */
  public void abort(FileUploadAbortReq req) {
    // 1. 校验 key 合法且与会话记录一致，防止误删其它会话
    String uploadId = requireUploadId(req.getUploadId());
    String key = requireKey(req.getKey());
    requireActiveSession(uploadId, key);
    // 2. 先 CAS：UPLOADING → ABORTED；抢不到说明已完成/已中止
    if (!casUploadStatus(
        uploadId, UploadSession.STATUS_UPLOADING, UploadSession.STATUS_ABORTED)) {
      throw BizException.of(409, "上传会话状态不允许此操作");
    }
    // 3. CAS 成功后再清理会话目录（session.json + 已上传分片）
    FileUtil.del(storage.resolveObject(sessionDirKey(uploadId)).toFile());
    log.info("分片上传已取消, uploadId={}, key={}", uploadId, key);
  }

  /** 直传分片（PUT 二进制体）。 */
  public FilePutPartResp putPart(String key, String uploadId, String partNumber, byte[] body) {
    // 1. 校验会话有效（存在且 key 一致），并解析分片号范围 [1, maxParts]
    UploadSession session = requireActiveSession(uploadId, requireKey(key));
    long number = parsePartNumber(partNumber, session.getMaxParts());
    // 2. 校验分片体非空且不超过 chunk_size
    requirePartBody(body);
    if (body.length > session.getChunkSize()) {
      throw BizException.badRequest("分片超过 chunk_size 上限");
    }
    // 3. 先写临时文件再原子改名，避免并发读取到半写状态
    writePartFile(uploadId, number, body);
    // 4. 返回分片元信息（size/sha256 供客户端比对）
    FilePutPartResp resp = new FilePutPartResp();
    resp.setPartNumber(String.valueOf(number));
    resp.setSize(String.valueOf(body.length));
    resp.setSha256(DigestUtil.sha256Hex(body));
    return resp;
  }

  /** 生成分片签名上传 URL（upload_via=signed_url 流程）。 */
  public FileUploadPartUrlResp partUrl(FileUploadPartUrlReq req) {
    // 1. 校验会话有效并解析分片号范围
    UploadSession session = requireActiveSession(req.getUploadId(), requireKey(req.getKey()));
    long number = parsePartNumber(req.getPartNumber(), session.getMaxParts());
    // 2. 可选 size/chunk_sha256 仅做格式与范围校验（预留字段，本地存储暂不强制比对）
    validateOptionalPartClaim(req.getSize(), req.getChunkSha256(), session.getChunkSize());
    // 3. 对分片对象 key 做 HMAC 签名，生成 PUT 形式的临时上传 URL（指向 /api/v1/file/signed）
    long expiresAt = Instant.now().getEpochSecond() + PART_URL_TTL_SECONDS;
    String uploadUrl = storage.signUrl("PUT", partKey(req.getUploadId(), number), expiresAt);
    // 4. 组装响应：URL、建议请求头与过期时间
    FileUploadPartUrlResp resp = new FileUploadPartUrlResp();
    resp.setUploadUrl(uploadUrl);
    resp.setHeaders(Map.of("Content-Type", "application/octet-stream"));
    resp.setExpiresAt(String.valueOf(expiresAt));
    return resp;
  }

  /** 已上传分片列表（按分片号升序）。 */
  public FileUploadPartsResp listParts(String key, String uploadId) {
    // 1. 校验 key 与会话一致性
    requireActiveSession(uploadId, requireKey(key));
    // 2. 扫描 parts 目录下正式分片文件（忽略 .tmp 临时文件），按分片号升序
    List<Path> partFiles = listPartFiles(uploadId);
    // 3. 逐片计算 size/sha256 组装条目
    List<FileUploadPartItem> items = new ArrayList<>(partFiles.size());
    for (Path part : partFiles) {
      PartDigest digest = partDigest(part);
      FileUploadPartItem item = new FileUploadPartItem();
      item.setPartNumber(String.valueOf(partNumberOf(part)));
      item.setSize(String.valueOf(digest.size()));
      item.setSha256(digest.sha256());
      items.add(item);
    }
    FileUploadPartsResp resp = new FileUploadPartsResp();
    resp.setItems(items);
    return resp;
  }

  /** 完成分片上传：归属校验 → 存储合并 → CAS 状态 + 写元信息；JVM 锁仅同进程辅助。 */
  public FileUploadCompleteResp complete(FileUploadCompleteReq req) {
    String lockKey = StrUtil.blankToDefault(req.getUploadId(), "");
    Object lock = completeLocks.computeIfAbsent(lockKey, k -> new Object());
    synchronized (lock) {
      try {
        return doComplete(req);
      } finally {
        // 同进程锁用完即摘除，避免 completeLocks 无限增长
        completeLocks.remove(lockKey, lock);
      }
    }
  }

  /** complete 执行体（须持有同进程会话锁调用）。 */
  private FileUploadCompleteResp doComplete(FileUploadCompleteReq req) {
    String uploadId = requireUploadId(req.getUploadId());
    String key = requireKey(req.getKey());
    // 1. 校验会话有效且 key 一致，解析合并计划（分片顺序与声明哈希）
    UploadSession session = requireActiveSession(uploadId, key);
    CompletePlan plan = planComplete(req, session);
    // 2. 逐片计算 SHA-256（作为 Merkle 叶子）；客户端声明过分片 sha256 时逐一比对
    List<String> shaList = new ArrayList<>(plan.partFiles().size());
    long totalSize = 0;
    for (Path part : plan.partFiles()) {
      PartDigest digest = partDigest(part);
      String declared = plan.declaredSha().get(partNumberOf(part));
      if (declared != null && !declared.equalsIgnoreCase(digest.sha256())) {
        throw BizException.badRequest("分片 " + partNumberOf(part) + " 的 sha256 校验不一致");
      }
      shaList.add(digest.sha256());
      totalSize += digest.size();
    }
    // 3. 计算 Merkle 根；客户端传了 merkle_sha256 时必须一致，防拼装结果与预期不符
    String merkle = merkleRoot(shaList);
    if (StrUtil.isNotBlank(req.getMerkleSha256())
        && !req.getMerkleSha256().equalsIgnoreCase(merkle)) {
      throw BizException.badRequest("merkle_sha256 校验不一致");
    }
    // 4. 存储合并放在状态 CAS 之前（无 DB 事务；演示服务无远程存储）
    concatParts(key, plan.partFiles());
    // 5. CAS UPLOADING→COMPLETED；失败则 409（与 abort/并发 complete 竞态）
    if (!casUploadStatus(
        uploadId, UploadSession.STATUS_UPLOADING, UploadSession.STATUS_COMPLETED)) {
      throw BizException.of(409, "上传会话状态不允许此操作");
    }
    // 6. 落盘 sidecar 元信息，随后删除会话目录
    int chunkCount = plan.partFiles().size();
    FileMeta meta = new FileMeta();
    meta.setKey(key);
    meta.setSize(totalSize);
    meta.setMerkleSha256(merkle);
    meta.setChunkCount(chunkCount);
    meta.setContentType(session.getContentType());
    meta.setUploadId(uploadId);
    meta.setCompletedAt(Instant.now().getEpochSecond());
    metaStore.save(meta);
    FileUtil.del(storage.resolveObject(sessionDirKey(uploadId)).toFile());
    log.info("分片上传完成, uploadId={}, key={}, size={}", uploadId, key, totalSize);
    // 7. 组装完成响应（口径与 head 一致）
    FileUploadCompleteResp resp = new FileUploadCompleteResp();
    resp.setKey(key);
    resp.setSize(String.valueOf(totalSize));
    resp.setMerkleSha256(merkle);
    resp.setChunkCount(String.valueOf(chunkCount));
    resp.setPublicUrl(FileUrls.publicUrl("", key));
    return resp;
  }

  /**
   * 过期上传会话 GC（对齐 gozero StartExpiredGC）：扫描 .uploads 删除过期未完成目录。
   *
   * @return 删除的会话目录数
   */
  public int gcExpired() {
    // 1. 委托本地 Store 按 expireAt/createdAt 清理（演示服务无 DB）
    int removed =
        storage.gcExpired(Instant.now().getEpochSecond(), storageConfig.getUploadExpireSeconds());
    if (removed > 0) {
      log.info("上传会话过期 GC 完成, diskRemoved={}", removed);
    }
    return removed;
  }

  /**
   * 会话状态 CAS（落盘 session.json）：仅当当前 status=from 时改为 to。
   * 演示服务无 DB，配合同进程锁使用；缺省 status 按上传中兼容旧会话。
   */
  private boolean casUploadStatus(String uploadId, int from, int to) {
    // 1. 加载会话；仅 404 视为抢状态失败，其它异常继续上抛
    UploadSession session;
    try {
      session = loadSession(uploadId);
    } catch (BizException ex) {
      if (ex.getCode() == 404) {
        return false;
      }
      throw ex;
    }
    // 2. 比较期望状态（null 视为 UPLOADING，兼容历史会话文件）
    int current =
        session.getStatus() == null ? UploadSession.STATUS_UPLOADING : session.getStatus();
    if (current != from) {
      return false;
    }
    // 3. 写回新状态；同进程由 completeLocks 串行，避免读改写交错
    session.setStatus(to);
    saveSession(uploadId, session);
    return true;
  }

  /**
   * 签名 PUT 落地分片：key 为 .uploads/{uploadId}/parts/{n}.bin 时按分片写入。
   *
   * @return true 表示已按分片路径处理；false 表示 key 非分片路径，由调用方按通用对象写入
   */
  public boolean writeSignedPartIfMatch(String key, byte[] body) {
    // 1. 仅处理本服务保留命名空间下的分片路径
    if (!key.startsWith(UPLOAD_PREFIX) || !key.endsWith(PART_SUFFIX)) {
      return false;
    }
    // 2. 解析 uploadId 与分片号（格式不符时按通用对象处理）
    String base = key.substring(UPLOAD_PREFIX.length(), key.length() - PART_SUFFIX.length());
    int slash = base.lastIndexOf('/');
    if (slash <= 0 || !base.substring(0, slash).endsWith("/" + PARTS_DIR)) {
      return false;
    }
    String uploadId = base.substring(0, slash - PARTS_DIR.length() - 1);
    if (uploadId.contains("/")) {
      return false;
    }
    // 3. 会话必须仍处于上传中（abort/complete 后签名 URL 即失效）
    UploadSession session = loadSession(uploadId);
    long number = parsePartNumber(base.substring(slash + 1), session.getMaxParts());
    // 4. 校验分片体并原子写入
    requirePartBody(body);
    if (body.length > session.getChunkSize()) {
      throw BizException.badRequest("分片超过 chunk_size 上限");
    }
    writePartFile(uploadId, number, body);
    return true;
  }

  /** 解析合并计划：分片有序文件列表 + 客户端声明的分片哈希。 */
  private CompletePlan planComplete(FileUploadCompleteReq req, UploadSession session) {
    // 1. 收集会话下已上传的正式分片（分片号 -> 文件，保持升序）
    Map<Long, Path> uploaded = new LinkedHashMap<>();
    for (Path part : listPartFiles(req.getUploadId())) {
      uploaded.put(partNumberOf(part), part);
    }
    if (uploaded.isEmpty()) {
      throw BizException.badRequest("无已上传分片");
    }
    // 2. 客户端声明 parts 时按声明顺序取用：校验范围、去重与存在性
    Map<Long, String> declaredSha = new HashMap<>();
    if (req.getParts() != null && !req.getParts().isEmpty()) {
      List<Path> ordered = new ArrayList<>(req.getParts().size());
      Set<Long> seen = new HashSet<>();
      for (FileUploadCompletePart part : req.getParts()) {
        long number = parsePartNumber(part.getPartNumber(), session.getMaxParts());
        if (!seen.add(number)) {
          throw BizException.badRequest("parts 存在重复分片");
        }
        Path file = uploaded.get(number);
        if (file == null) {
          throw BizException.badRequest("分片 " + number + " 未上传");
        }
        if (StrUtil.isNotBlank(part.getSha256())) {
          declaredSha.put(number, part.getSha256());
        }
        ordered.add(file);
      }
      return new CompletePlan(ordered, declaredSha);
    }
    // 3. 未声明时使用全部已上传分片升序合并
    return new CompletePlan(new ArrayList<>(uploaded.values()), declaredSha);
  }

  /** 按序合并分片文件写入目标对象（覆盖写）。 */
  private void concatParts(String key, List<Path> partFiles) {
    // 1. 确保目标父目录存在（对象 key 可含多级路径）
    // 2. 依次把每个分片文件拷入目标输出流，避免整包载入内存
    // 3. 输出流由 try-with-resources 关闭；任一分片失败即整体失败，会话仍在可重试覆盖
    Path target = storage.resolveObject(key);
    try {
      Path parent = target.getParent();
      if (parent != null) {
        Files.createDirectories(parent);
      }
      try (OutputStream out = Files.newOutputStream(target)) {
        for (Path part : partFiles) {
          Files.copy(part, out);
        }
      }
    } catch (IOException ex) {
      log.error("合并分片失败, key={}", key, ex);
      throw BizException.system("合并分片失败");
    }
  }

  /** 按分片 SHA-256 计算 Merkle 根：两两合并 sha256(left||right)，奇数末位直接上移；单片即其自身。 */
  private String merkleRoot(List<String> partSha256) {
    // 1. 叶子层为各分片摘要字节
    List<byte[]> level = new ArrayList<>(partSha256.size());
    for (String sha : partSha256) {
      level.add(HexUtil.decodeHex(sha));
    }
    // 2. 逐层两两合并，直到只剩一个根节点
    while (level.size() > 1) {
      List<byte[]> next = new ArrayList<>((level.size() + 1) / 2);
      for (int i = 0; i < level.size(); i += 2) {
        if (i + 1 < level.size()) {
          byte[] left = level.get(i);
          byte[] right = level.get(i + 1);
          byte[] merged = new byte[left.length + right.length];
          System.arraycopy(left, 0, merged, 0, left.length);
          System.arraycopy(right, 0, merged, left.length, right.length);
          next.add(DigestUtil.sha256(merged));
        } else {
          next.add(level.get(i));
        }
      }
      level = next;
    }
    // 3. 根节点转 hex 输出
    return HexUtil.encodeHexStr(level.getFirst());
  }

  /** 写入分片文件：先写唯一临时文件再原子改名为正式分片文件。 */
  private void writePartFile(String uploadId, long partNumber, byte[] body) {
    try {
      // 1. 临时文件名带随机串，避免并发写同一分片号时互相覆盖临时文件
      Path partsDir = storage.resolveObject(partsDirKey(uploadId));
      Files.createDirectories(partsDir);
      Path tmp =
          partsDir.resolve(
              partNumber + "." + UUID.randomUUID().toString().replace("-", "") + ".tmp");
      Path target = partsDir.resolve(partNumber + PART_SUFFIX);
      Files.write(tmp, body);
      // 2. 原子改名失败（文件系统不支持）时退化为普通替换
      try {
        Files.move(
            tmp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      } catch (AtomicMoveNotSupportedException ex) {
        Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
      }
    } catch (IOException ex) {
      log.error("写入分片失败, uploadId={}, partNumber={}", uploadId, partNumber, ex);
      throw BizException.system("写入分片失败");
    }
  }

  /** 列出会话下已上传的正式分片文件（按分片号升序）。 */
  private List<Path> listPartFiles(String uploadId) {
    Path partsDir = storage.resolveObject(partsDirKey(uploadId));
    if (!Files.isDirectory(partsDir)) {
      return List.of();
    }
    try (Stream<Path> children = Files.list(partsDir)) {
      return children
          .filter(p -> p.getFileName().toString().matches("\\d+\\.bin"))
          .sorted(Comparator.comparingLong(FileUploadService::partNumberOf))
          .toList();
    } catch (IOException ex) {
      log.error("扫描分片目录失败, uploadId={}", uploadId, ex);
      throw BizException.system("读取分片列表失败");
    }
  }

  /** 从分片文件名解析分片号（非法文件名兜底为最大值，排序时沉底且不会被合并选中）。 */
  private static long partNumberOf(Path path) {
    String name = path.getFileName().toString();
    try {
      return Long.parseLong(name.substring(0, name.length() - PART_SUFFIX.length()));
    } catch (NumberFormatException ex) {
      return Long.MAX_VALUE;
    }
  }

  /** 分片摘要：文件大小与 SHA-256。 */
  private PartDigest partDigest(Path part) {
    try (InputStream in = Files.newInputStream(part)) {
      return new PartDigest(Files.size(part), DigestUtil.sha256Hex(in));
    } catch (IOException ex) {
      log.error("读取分片失败, file={}", part, ex);
      throw BizException.system("读取分片失败");
    }
  }

  /** 校验可选的分片大小与分片 SHA-256 声明（格式层面）。 */
  private void validateOptionalPartClaim(String size, String chunkSha256, long chunkSizeLimit) {
    // 1. size 声明必须为正数且不超过 chunk_size
    if (StrUtil.isNotBlank(size)) {
      long value = parseLong(size, "size");
      if (value <= 0 || value > chunkSizeLimit) {
        throw BizException.badRequest("size 超出分片大小限制");
      }
    }
    // 2. chunk_sha256 声明必须为 64 位十六进制
    if (StrUtil.isNotBlank(chunkSha256) && !chunkSha256.matches("[0-9a-fA-F]{64}")) {
      throw BizException.badRequest("chunk_sha256 格式无效");
    }
  }

  /** 加载上传会话；不存在按 404 处理（abort/complete 后的会话均视为不存在）。 */
  private UploadSession loadSession(String uploadId) {
    Path file = storage.resolveObject(sessionFileKey(uploadId));
    if (!Files.exists(file)) {
      throw BizException.of(404, "上传会话不存在");
    }
    try {
      return objectMapper.readValue(file.toFile(), UploadSession.class);
    } catch (Exception ex) {
      log.error("读取上传会话失败, uploadId={}", uploadId, ex);
      throw BizException.system("读取上传会话失败");
    }
  }

  /** 持久化上传会话。 */
  private void saveSession(String uploadId, UploadSession session) {
    try {
      byte[] json = objectMapper.writeValueAsBytes(session);
      storage.putBytes(sessionFileKey(uploadId), json);
    } catch (Exception ex) {
      log.error("写入上传会话失败, uploadId={}", uploadId, ex);
      throw BizException.system("初始化上传会话失败");
    }
  }

  /** 校验会话处于上传中、未过期且 key 与会话记录一致。 */
  private UploadSession requireActiveSession(String uploadId, String key) {
    UploadSession session = loadSession(uploadId);
    if (!session.getKey().equals(key)) {
      throw BizException.badRequest("key 与上传会话不一致");
    }
    // 过期会话拒绝继续分片/合并（对齐 gozero ExpireAt 校验）
    if (session.getExpireAt() > 0
        && Instant.now().getEpochSecond() > session.getExpireAt()) {
      throw BizException.badRequest("上传会话已过期");
    }
    return session;
  }

  /** 校验并规范业务 key：非空、不占用隐藏前缀、不含路径穿越。 */
  private String requireKey(String key) {
    // 1. 非空校验
    if (StrUtil.isBlank(key)) {
      throw BizException.badRequest("key 不能为空");
    }
    // 2. 首段以 . 开头的 key 保留给内部目录（.uploads/.meta），避免与业务对象混淆
    if (key.startsWith(".")) {
      throw BizException.badRequest("key 不能使用保留前缀");
    }
    // 3. 路径穿越在入口即拒绝（存储层 resolveObject 亦有兜底）
    if (key.contains("..")) {
      throw BizException.badRequest("key 非法");
    }
    return key;
  }

  /** 校验 upload_id 非空。 */
  private String requireUploadId(String uploadId) {
    if (StrUtil.isBlank(uploadId)) {
      throw BizException.badRequest("upload_id 不能为空");
    }
    return uploadId;
  }

  /** 校验分片体非空。 */
  private void requirePartBody(byte[] body) {
    if (body == null || body.length == 0) {
      throw BizException.badRequest("分片内容不能为空");
    }
  }

  /** 解析并校验分片号：必须为 [1, maxParts] 内的整数。 */
  private long parsePartNumber(String partNumber, long maxParts) {
    long number = parseLong(partNumber, "part_number");
    if (number < 1 || number > maxParts) {
      throw BizException.badRequest("part_number 超出范围");
    }
    return number;
  }

  /** 解析数字字符串（数字字符串约定的站内转换入口），失败时按业务错误拒绝。 */
  private long parseLong(String value, String field) {
    if (StrUtil.isBlank(value)) {
      throw BizException.badRequest(field + " 不能为空");
    }
    try {
      return Long.parseLong(value.trim());
    } catch (NumberFormatException ex) {
      throw BizException.badRequest(field + " 无效");
    }
  }

  /** Content-Type 缺省回退。 */
  private String defaultContentType(String contentType) {
    return StrUtil.blankToDefault(contentType, DEFAULT_CONTENT_TYPE);
  }

  /** 会话目录 key：.uploads/{uploadId} */
  private String sessionDirKey(String uploadId) {
    return UPLOAD_PREFIX + requireUploadId(uploadId);
  }

  /** 会话描述文件 key：.uploads/{uploadId}/session.json */
  private String sessionFileKey(String uploadId) {
    return sessionDirKey(uploadId) + "/" + SESSION_FILE;
  }

  /** 分片目录 key：.uploads/{uploadId}/parts */
  private String partsDirKey(String uploadId) {
    return sessionDirKey(uploadId) + "/" + PARTS_DIR;
  }

  /** 分片文件 key：.uploads/{uploadId}/parts/{n}.bin */
  private String partKey(String uploadId, long partNumber) {
    return partsDirKey(uploadId) + "/" + partNumber + PART_SUFFIX;
  }

  /** 分片摘要载体 */
  private record PartDigest(long size, String sha256) {}

  /** 合并计划载体：有序分片文件 + 客户端声明哈希 */
  private record CompletePlan(List<Path> partFiles, Map<Long, String> declaredSha) {}
}
