package io.github.jiangbyte.light.system.modular.file.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.auth.SaTokenKits;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.storage.FileTypeValidator;
import io.github.jiangbyte.light.common.storage.LocalObjectStorage;
import io.github.jiangbyte.light.common.storage.S3ObjectStorage;
import io.github.jiangbyte.light.common.storage.StorageManager;
import io.github.jiangbyte.light.common.storage.StorageSettings;
import io.github.jiangbyte.light.system.modular.file.result.FilePutPartResult;
import io.github.jiangbyte.light.system.modular.file.param.FileUploadAbortParam;
import io.github.jiangbyte.light.system.modular.file.param.FileUploadCompletePartParam;
import io.github.jiangbyte.light.system.modular.file.param.FileUploadCompleteParam;
import io.github.jiangbyte.light.system.modular.file.result.FileUploadCompleteResult;
import io.github.jiangbyte.light.system.modular.file.param.FileUploadInitParam;
import io.github.jiangbyte.light.system.modular.file.result.FileUploadInitResult;
import io.github.jiangbyte.light.system.modular.file.result.FileUploadPartResult;
import io.github.jiangbyte.light.system.modular.file.param.FileUploadPartUrlParam;
import io.github.jiangbyte.light.system.modular.file.result.FileUploadPartUrlResult;
import io.github.jiangbyte.light.system.modular.file.result.FileUploadPartsResult;
import io.github.jiangbyte.light.system.modular.file.entity.SysFile;
import io.github.jiangbyte.light.system.modular.file.entity.SysFileUpload;
import io.github.jiangbyte.light.system.modular.file.mapper.SysFileMapper;
import io.github.jiangbyte.light.system.modular.file.mapper.SysFileUploadMapper;
import io.github.jiangbyte.light.system.modular.file.model.UploadSession;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.ObjectMapper;

/**
 * 系统分片上传业务：object_key 由服务端生成，会话与分片以文件形式落盘在存储根 .uploads/{uploadId}/ 下（重启不丢）；会话生命周期同步登记到
 * sys_file_upload， 完成合并后写入 sys_file 元数据并返回记录 ID。 会话存在即视为上传中；abort/complete 后删除会话目录，会话即作废（天然防重复提交）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileUploadService {

    /**
     * 上传会话保留命名空间前缀（业务 key 不允许占用）
     */
    private static final String UPLOAD_PREFIX = ".uploads/";

    /**
     * 正式分片文件后缀
     */
    private static final String PART_SUFFIX = ".bin";

    /**
     * 会话描述文件名
     */
    private static final String SESSION_FILE = "session.json";

    /**
     * 分片目录名
     */
    private static final String PARTS_DIR = "parts";

    /**
     * 签名分片 URL 默认有效期（秒）
     */
    private static final long PART_URL_TTL_SECONDS = 900;

    /**
     * 分片经由 part_url 签名上传（与 gozero 对齐）
     */
    private static final String UPLOAD_VIA_PART_URL = "part_url";

    /**
     * 缺省 Content-Type
     */
    private static final String DEFAULT_CONTENT_TYPE = "application/octet-stream";

    /** 缺省业务类型 */
    /**
     * 管理端默认业务前缀：object_key 形如 sys/{date}/{uploadId}。
     */
    private static final String DEFAULT_BIZ_TYPE = "sys";

    /**
     * 业务类型合法形态（用于 object_key 分级，防路径注入）
     */
    private static final java.util.regex.Pattern BIZ_TYPE_RE =
            java.util.regex.Pattern.compile("^[a-zA-Z0-9_-]{1,64}$");

    /**
     * object_key 日期段格式
     */
    private static final DateTimeFormatter KEY_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final StorageManager storageManager;
    private final ObjectMapper objectMapper;
    private final SysFileMapper sysFileMapper;
    private final SysFileUploadMapper sysFileUploadMapper;
    private final PlatformTransactionManager transactionManager;
    /**
     * complete 同进程互斥：仅辅助串行化；跨节点以 DB CAS 为最终裁决
     */
    private final ConcurrentHashMap<String, Object> completeLocks = new ConcurrentHashMap<>();

    private LocalObjectStorage storage() {
        return storageManager.store();
    }

    /**
     * 初始化分片上传：服务端生成 object_key，登记会话（磁盘 + DB）。
     */
    public FileUploadInitResult init(FileUploadInitParam req) {
        // 1. 原始文件名必填（清洗长度），Content-Type 缺省回退
        String originalName = StrUtil.trimToEmpty(req == null ? null : req.getOriginalName());
        if (StrUtil.isBlank(originalName)) {
            throw BizException.badRequest("original_name 不能为空");
        }
        if (originalName.length() > 255) {
            throw BizException.badRequest("original_name 过长");
        }
        // 2. Content-Type 必填后再做扩展名 / MIME 白名单（对齐 gozero，空 CT 直接拒绝）
        String contentType = StrUtil.trimToEmpty(req.getContentType());
        if (contentType.length() > 128) {
            throw BizException.badRequest("content_type 过长");
        }
        FileTypeValidator.validateUpload(
                originalName, contentType, storageManager.settings().getAllowedExtensions());
        // 3. 业务类型 / 业务关联ID 规整：biz_type 参与构造 object_key，必须严格白名单形态
        String bizType = StrUtil.trimToEmpty(req.getBizType());
        if (StrUtil.isBlank(bizType)) {
            bizType = DEFAULT_BIZ_TYPE;
        }
        if (!BIZ_TYPE_RE.matcher(bizType).matches()) {
            throw BizException.badRequest("biz_type 无效");
        }
        long bizId =
                req.getBizId() == null ? 0L : req.getBizId();
        // 4. 生成 object_key（{sys}/{userId}/{yyyy}/{rand}_{safeName}）
        long userId = SaTokenKits.SYSTEM.getLoginIdAsLong();
        String objectKey =
                io.github.jiangbyte.light.common.storage.ObjectKeys.buildObjectKey(
                        "sys", userId, originalName);
        // 5. 取热配置快照
        StorageSettings settings = storageManager.settings();
        long nowEpoch = Instant.now().getEpochSecond();
        long expireSec =
                settings.getUploadExpireSeconds() > 0
                        ? settings.getUploadExpireSeconds()
                        : StorageSettings.DEFAULT_UPLOAD_EXPIRE_SECONDS;
        long chunkSize = settings.getChunkSizeBytes();
        int maxParts = settings.maxParts();
        String uploadId;
        if (settings.isS3()) {
            // S3：创建 multipart，uploadId 为 S3 会话 ID；无本地会话文件
            uploadId = storageManager.s3().initiate(objectKey, contentType);
        } else {
            // 本地：自有会话 ID + 落盘 session.json
            uploadId = UUID.randomUUID().toString().replace("-", "");
            UploadSession session = new UploadSession();
            session.setKey(objectKey);
            session.setContentType(contentType);
            session.setChunkSize(chunkSize);
            session.setMaxParts(maxParts);
            session.setUploadVia(UPLOAD_VIA_PART_URL);
            session.setCreatedAt(nowEpoch);
            session.setExpireAt(nowEpoch + expireSec);
            session.setOriginalName(originalName);
            session.setBizType(bizType);
            session.setBizId(bizId);
            session.setUserId(userId);
            saveSession(uploadId, session);
        }
        // 6. 登记上传会话生命周期（sys_file_upload，status=0 上传中）
        LocalDateTime now = LocalDateTime.now();
        SysFileUpload row = new SysFileUpload();
        row.setUploadId(uploadId);
        row.setObjectKey(objectKey);
        row.setOriginalName(originalName);
        row.setContentType(contentType);
        row.setBizType(bizType);
        row.setBizId(bizId);
        row.setStatus(SysFileUpload.STATUS_UPLOADING);
        row.setExpireAt(now.plusSeconds(expireSec));
        row.setCreatedBy(userId);
        row.setCreatedAt(now);
        row.setUpdatedAt(now);
        sysFileUploadMapper.insert(row);
        io.github.jiangbyte.light.common.audit.AuditSummary.set("初始化文件上传 " + originalName);
        log.info("初始化分片上传, uploadId={}, objectKey={}, userId={}", uploadId, objectKey, userId);
        // 7. 组装初始化响应：provider/access_mode/chunk/max_parts 来自 sys_config
        FileUploadInitResult resp = new FileUploadInitResult();
        resp.setUploadId(uploadId);
        resp.setObjectKey(objectKey);
        resp.setProvider(settings.getProvider());
        resp.setAccessMode(settings.getAccessMode());
        resp.setChunkSize(String.valueOf(chunkSize));
        resp.setMaxParts(String.valueOf(maxParts));
        resp.setUploadVia(UPLOAD_VIA_PART_URL);
        resp.setPublicUrl(settings.assemblePublicUrl(objectKey));
        return resp;
    }

    /**
     * 取消分片上传：先 CAS 抢状态再清理（本地目录 / S3 multipart，对齐 gozero abort）。
     */
    public void abort(FileUploadAbortParam req) {
        String uploadId = requireUploadId(req.getUploadId());
        // S3：DB 会话归属校验 → CAS → 取消 multipart
        if (storageManager.isS3()) {
            requireOwnedDbUpload(uploadId, requireKey(req.getObjectKey()));
            if (!casUploadStatus(
                    uploadId, SysFileUpload.STATUS_UPLOADING, SysFileUpload.STATUS_ABORTED)) {
                throw BizException.of(409, "上传会话状态不允许此操作");
            }
            storageManager.s3().abort(req.getObjectKey(), uploadId);
            log.info("S3 分片上传已取消, uploadId={}", uploadId);
            return;
        }
        // 本地：磁盘会话归属校验 → CAS → 清理会话目录
        requireOwnedSession(uploadId, req.getObjectKey());
        if (!casUploadStatus(uploadId, SysFileUpload.STATUS_UPLOADING, SysFileUpload.STATUS_ABORTED)) {
            throw BizException.of(409, "上传会话状态不允许此操作");
        }
        FileUtil.del(storage().resolveObject(sessionDirKey(uploadId)).toFile());
        log.info("分片上传已取消, uploadId={}", uploadId);
    }

    /**
     * 直传分片（PUT 二进制体，需登录且为会话归属人）。
     */
    public FilePutPartResult putPart(
            String objectKey, String uploadId, String partNumber, byte[] body) {
        // S3 仅支持直传预签名，不接收服务端分片流（ServerPutPart=false）
        if (storageManager.isS3()) {
            throw BizException.badRequest("当前存储不支持服务端收流分片");
        }
        // 1. 校验会话归属并解析分片号范围 [1, maxParts]
        UploadSession session = requireOwnedSession(requireUploadId(uploadId), requireKey(objectKey));
        long number = parsePartNumber(partNumber, session.getMaxParts());
        // 2. 校验分片体非空且不超过 chunk_size
        requirePartBody(body);
        if (body.length > session.getChunkSize()) {
            throw BizException.badRequest("分片超过 chunk_size 上限");
        }
        // 3. 先写临时文件再原子改名，避免并发读取到半写状态
        writePartFile(uploadId, number, body);
        // 4. 返回分片元信息（size/sha256 供客户端比对）
        FilePutPartResult resp = new FilePutPartResult();
        resp.setPartNumber(number);
        resp.setSize(String.valueOf(body.length));
        resp.setSha256(DigestUtil.sha256Hex(body));
        return resp;
    }

    /**
     * 生成分片签名上传 URL（upload_via=signed_url 流程；S3 走预签名直传）。
     */
    public FileUploadPartUrlResult partUrl(FileUploadPartUrlParam req) {
        if (storageManager.isS3()) {
            return partUrlS3(req);
        }
        // 1. 校验会话归属并解析分片号范围
        UploadSession session =
                requireOwnedSession(requireUploadId(req.getUploadId()), requireKey(req.getObjectKey()));
        long number = parsePartNumber(req.getPartNumber(), session.getMaxParts());
        // 2. 可选 size/chunk_sha256 仅做格式与范围校验（预留字段，本地存储暂不强制比对）
        validateOptionalPartClaim(req.getSize(), req.getChunkSha256(), session.getChunkSize());
        // 3. 对分片对象 key 做 HMAC 签名，生成 PUT 形式的临时上传 URL（指向 /api/v1/file/signed）
        long expiresAt = Instant.now().getEpochSecond() + PART_URL_TTL_SECONDS;
        String uploadUrl = storage().signUrl("PUT", partKey(req.getUploadId(), number), expiresAt);
        // 4. 组装响应：URL、建议请求头与过期时间
        FileUploadPartUrlResult resp = new FileUploadPartUrlResult();
        resp.setUploadUrl(uploadUrl);
        resp.setHeaders(Map.of("Content-Type", "application/octet-stream"));
        resp.setExpiresAt(String.valueOf(expiresAt));
        return resp;
    }

    /**
     * S3 分片预签名：校验 DB 会话归属后下发 UploadPart 预签名 URL（带 checksum）。
     */
    private FileUploadPartUrlResult partUrlS3(FileUploadPartUrlParam req) {
        String uploadId = requireUploadId(req.getUploadId());
        String objectKey = requireKey(req.getObjectKey());
        requireOwnedDbUpload(uploadId, objectKey);
        long number = parsePartNumber(req.getPartNumber(), storageManager.settings().maxParts());
        Long size = StrUtil.isBlank(req.getSize()) ? null : parseLong(req.getSize(), "size");
        S3ObjectStorage.PartPrep prep =
                storageManager
                        .s3()
                        .preparePart(objectKey, uploadId, (int) number, req.getChunkSha256(), size);
        FileUploadPartUrlResult resp = new FileUploadPartUrlResult();
        resp.setUploadUrl(prep.uploadUrl());
        resp.setHeaders(prep.headers());
        resp.setExpiresAt(String.valueOf(prep.expiresAtEpochSec()));
        return resp;
    }

    /**
     * 已上传分片列表（按分片号升序）。
     */
    public FileUploadPartsResult listParts(String objectKey, String uploadId) {
        if (storageManager.isS3()) {
            SysFileUpload row = requireOwnedDbUpload(requireUploadId(uploadId), requireKey(objectKey));
            List<FileUploadPartResult> s3Items = new ArrayList<>();
            for (S3ObjectStorage.PartResult p :
                    storageManager.s3().listParts(row.getObjectKey(), row.getUploadId())) {
                FileUploadPartResult item = new FileUploadPartResult();
                item.setPartNumber((long) p.partNumber());
                item.setSize(String.valueOf(p.size()));
                item.setSha256(p.sha256());
                s3Items.add(item);
            }
            FileUploadPartsResult s3Resp = new FileUploadPartsResult();
            s3Resp.setItems(s3Items);
            return s3Resp;
        }
        // 1. 校验会话归属与 object_key 一致性
        requireOwnedSession(requireUploadId(uploadId), requireKey(objectKey));
        // 2. 扫描 parts 目录下正式分片文件（忽略 .tmp 临时文件），按分片号升序
        List<Path> partFiles = listPartFiles(uploadId);
        // 3. 逐片计算 size/sha256 组装条目
        List<FileUploadPartResult> items = new ArrayList<>(partFiles.size());
        for (Path part : partFiles) {
            PartDigest digest = partDigest(part);
            FileUploadPartResult item = new FileUploadPartResult();
            item.setPartNumber(partNumberOf(part));
            item.setSize(String.valueOf(digest.size()));
            item.setSha256(digest.sha256());
            items.add(item);
        }
        FileUploadPartsResult resp = new FileUploadPartsResult();
        resp.setItems(items);
        return resp;
    }

    /**
     * 完成分片上传：归属校验 → 存储合并（事务外）→ 短事务写元数据 + CAS。
     */
    public FileUploadCompleteResult complete(FileUploadCompleteParam req) {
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

    /**
     * complete 执行体（须持有同进程会话锁调用；跨节点以 DB CAS 裁决）。
     */
    private FileUploadCompleteResult doComplete(FileUploadCompleteParam req) {
        if (storageManager.isS3()) {
            return doCompleteS3(req);
        }
        String uploadId = requireUploadId(req.getUploadId());
        String objectKey = requireKey(req.getObjectKey());
        // 1. 校验会话归属有效且 object_key 一致，解析合并计划（分片顺序与声明哈希）
        UploadSession session = requireOwnedSession(uploadId, objectKey);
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
        // 3. 计算 Merkle 根（canonical，对齐 gozero）；客户端传了 merkle_sha256 时必须一致
        String merkle =
                io.github.jiangbyte.light.common.storage.Integrity.merkleSha256(
                        session.getChunkSize(), shaList);
        if (StrUtil.isNotBlank(req.getMerkleSha256())
                && !req.getMerkleSha256().equalsIgnoreCase(merkle)) {
            throw BizException.badRequest("merkle_sha256 校验不一致");
        }
        // 4. 存储合并放在事务外，避免长 IO 占用 DB 连接
        concatParts(objectKey, plan.partFiles());
        // 5. 短事务：写 sys_file 元数据 + CAS UPLOADING→COMPLETED；CAS 失败回滚元数据并 409
        int chunkCount = plan.partFiles().size();
        long fileId =
                persistCompleteMetaAndCas(session, uploadId, objectKey, totalSize, merkle, chunkCount);
        // 6. CAS 成功后删除会话目录（重复 complete / abort 将因 CAS 失败被拒）
        FileUtil.del(storage().resolveObject(sessionDirKey(uploadId)).toFile());
        log.info(
                "分片上传完成, uploadId={}, objectKey={}, size={}, fileId={}",
                uploadId,
                objectKey,
                totalSize,
                fileId);
        // 7. 组装完成响应（id 供后续下载 URL 等场景使用）
        FileUploadCompleteResult resp = new FileUploadCompleteResult();
        resp.setId(fileId);
        resp.setObjectKey(objectKey);
        resp.setSize(String.valueOf(totalSize));
        resp.setMerkleSha256(merkle);
        resp.setChunkCount(chunkCount);
        resp.setUrl(storageManager.settings().assemblePublicUrl(objectKey));
        io.github.jiangbyte.light.common.audit.AuditSummary.set("完成文件上传 " + session.getOriginalName());
        return resp;
    }

    /**
     * S3 完成：服务端 ListParts 事实交叉校验后 CompleteMultipartUpload，再落元数据。
     */
    private FileUploadCompleteResult doCompleteS3(FileUploadCompleteParam req) {
        String uploadId = requireUploadId(req.getUploadId());
        String objectKey = requireKey(req.getObjectKey());
        SysFileUpload row = requireOwnedDbUpload(uploadId, objectKey);
        // 1. 客户端声明分片
        List<S3ObjectStorage.PartResult> claimed = new ArrayList<>();
        if (req.getParts() != null) {
            for (FileUploadCompletePartParam p : req.getParts()) {
                long n = parsePartNumber(p.getPartNumber(), storageManager.settings().maxParts());
                long size = StrUtil.isBlank(p.getSize()) ? 0L : parseLong(p.getSize(), "size");
                claimed.add(new S3ObjectStorage.PartResult((int) n, size, p.getSha256(), p.getEtag()));
            }
        }
        // 2. S3 完成（交叉校验 + merkle）
        S3ObjectStorage.ObjectInfo info =
                storageManager.s3().complete(objectKey, uploadId, claimed, req.getMerkleSha256());
        // 3. 构造临时会话用于元数据落库
        UploadSession session = new UploadSession();
        session.setKey(objectKey);
        session.setOriginalName(row.getOriginalName());
        session.setContentType(row.getContentType());
        session.setBizType(row.getBizType());
        session.setBizId(row.getBizId() == null ? 0L : row.getBizId());
        session.setUserId(row.getCreatedBy());
        session.setChunkSize(storageManager.settings().getChunkSizeBytes());
        // 4. 短事务写 sys_file 元数据 + CAS
        long fileId =
                persistCompleteMetaAndCas(
                        session, uploadId, objectKey, info.size(), info.merkleSha256(), info.chunkCount());
        // 5. 删除 DB 会话行
        sysFileUploadMapper.delete(
                new LambdaQueryWrapper<SysFileUpload>().eq(SysFileUpload::getUploadId, uploadId));
        // 6. 响应
        FileUploadCompleteResult resp = new FileUploadCompleteResult();
        resp.setId(fileId);
        resp.setObjectKey(objectKey);
        resp.setSize(String.valueOf(info.size()));
        resp.setMerkleSha256(info.merkleSha256());
        resp.setChunkCount(info.chunkCount());
        resp.setUrl(storageManager.settings().assemblePublicUrl(objectKey));
        io.github.jiangbyte.light.common.audit.AuditSummary.set("完成文件上传 " + row.getOriginalName());
        return resp;
    }

    /**
     * 加载并校验 S3 上传的 DB 会话归属（当前用户、object_key、状态、过期）。
     */
    private SysFileUpload requireOwnedDbUpload(String uploadId, String objectKey) {
        SysFileUpload row =
                sysFileUploadMapper.selectOne(
                        new LambdaQueryWrapper<SysFileUpload>().eq(SysFileUpload::getUploadId, uploadId));
        if (row == null) {
            throw BizException.of(404, "上传会话不存在");
        }
        if (!objectKey.equals(row.getObjectKey())) {
            throw BizException.forbidden("无权操作该上传会话");
        }
        if (row.getCreatedBy() == null || row.getCreatedBy() != SaTokenKits.SYSTEM.getLoginIdAsLong()) {
            throw BizException.forbidden("无权操作该上传会话");
        }
        if (row.getStatus() == null || row.getStatus() != SysFileUpload.STATUS_UPLOADING) {
            throw BizException.of(409, "上传会话状态不允许此操作");
        }
        if (row.getExpireAt() != null && row.getExpireAt().isBefore(LocalDateTime.now())) {
            throw BizException.of(410, "上传会话已过期");
        }
        return row;
    }

    /**
     * 短事务落库元数据并 CAS 会话状态；CAS 抢不到则抛 409 并回滚元数据写入。
     */
    private long persistCompleteMetaAndCas(
            UploadSession session,
            String uploadId,
            String objectKey,
            long totalSize,
            String merkle,
            int chunkCount) {
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        Long fileId =
                tx.execute(
                        status -> {
                            // 1. 写入 / 幂等覆盖 sys_file 元数据
                            long id = saveSysFile(session, objectKey, totalSize, merkle, chunkCount);
                            // 2. CAS 抢完成态；失败说明与 abort/并发 complete 竞态
                            if (!casUploadStatus(
                                    uploadId, SysFileUpload.STATUS_UPLOADING, SysFileUpload.STATUS_COMPLETED)) {
                                throw BizException.of(409, "上传会话状态不允许此操作");
                            }
                            return id;
                        });
        return fileId == null ? 0L : fileId;
    }

    /**
     * CAS 上传会话状态：仅当当前 status=from 时更新为 to；RowsAffected==1 表示抢到。
     */
    private boolean casUploadStatus(String uploadId, int from, int to) {
        int rows =
                sysFileUploadMapper.update(
                        null,
                        new LambdaUpdateWrapper<SysFileUpload>()
                                .eq(SysFileUpload::getUploadId, uploadId)
                                .eq(SysFileUpload::getStatus, from)
                                .set(SysFileUpload::getStatus, to)
                                .set(SysFileUpload::getUpdatedAt, LocalDateTime.now()));
        return rows == 1;
    }

    /**
     * 过期上传会话 GC（对齐 gozero StartExpiredGC）：DB 先 CAS→ABORTED，再清磁盘；最后扫孤儿目录。
     *
     * @return 本轮清理的会话数（DB CAS 成功 + 磁盘孤儿）
     */
    public int gcExpired() {
        // 1. 分批捞取已过期仍 UPLOADING 的会话（每批 500，最多 4 批，避免单次占用过久）
        LocalDateTime now = LocalDateTime.now();
        int marked = 0;
        for (int round = 0; round < 4; round++) {
            List<SysFileUpload> rows =
                    sysFileUploadMapper
                            .selectPage(
                                    new Page<>(1, 500, false),
                                    new LambdaQueryWrapper<SysFileUpload>()
                                            .select(SysFileUpload::getUploadId, SysFileUpload::getObjectKey)
                                            .eq(SysFileUpload::getStatus, SysFileUpload.STATUS_UPLOADING)
                                            .lt(SysFileUpload::getExpireAt, now))
                            .getRecords();
            if (rows == null || rows.isEmpty()) {
                break;
            }
            for (SysFileUpload row : rows) {
                String uploadId = row.getUploadId();
                if (StrUtil.isBlank(uploadId)) {
                    continue;
                }
                // 2. 先 CAS 抢状态，再删会话目录（与 abort 同序）
                if (!casUploadStatus(
                        uploadId, SysFileUpload.STATUS_UPLOADING, SysFileUpload.STATUS_ABORTED)) {
                    continue;
                }
                try {
                    if (storageManager.isS3()) {
                        storageManager.s3().abort(row.getObjectKey(), uploadId);
                    } else {
                        FileUtil.del(storage().resolveObject(sessionDirKey(uploadId)).toFile());
                    }
                } catch (Exception ex) {
                    log.warn("过期上传会话清理失败, uploadId={}, err={}", uploadId, ex.getMessage());
                }
                marked++;
            }
            if (rows.size() < 500) {
                break;
            }
        }
        // 3. 磁盘孤儿扫尾（对齐 gozero store.GCExpired；已 CAS 删除的不会再命中）
        int disk = 0;
        try {
            disk = storageManager.gcExpired();
        } catch (Exception ex) {
            log.warn("storage GCExpired 失败: {}", ex.getMessage());
        }
        int total = marked + disk;
        if (total > 0) {
            log.info("上传会话过期 GC 完成, dbAborted={}, diskRemoved={}, total={}", marked, disk, total);
        }
        return total;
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
        // 3. 会话必须仍处于上传中（abort/complete 后签名 URL 即失效；签名路径无登录态，不校验归属）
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

    /**
     * 落库 / 更新 sys_file 元数据记录，返回记录 ID。
     */
    private long saveSysFile(
            UploadSession session, String objectKey, long totalSize, String merkle, int chunkCount) {
        LocalDateTime now = LocalDateTime.now();
        // 1. 先按 object_key 查存量记录（唯一键），存在则覆盖更新
        SysFile existing =
                sysFileMapper.selectOne(
                        new LambdaQueryWrapper<SysFile>().eq(SysFile::getObjectKey, objectKey));
        StorageSettings settings = storageManager.settings();
        if (existing != null) {
            applyUploadSession(session, existing, false);
            existing.setObjectKey(objectKey);
            existing.setSizeBytes(totalSize);
            existing.setMerkleSha256(merkle);
            existing.setChunkCount(chunkCount);
            existing.setProvider(settings.getProvider());
            existing.setAccessMode(settings.getAccessMode());
            existing.setUpdatedAt(now);
            sysFileMapper.updateById(existing);
            return existing.getId();
        }
        // 2. 无存量则插入新记录（会话字段由转换器映射，其余补齐）
        SysFile row = newSysFileFromSession(session);
        row.setObjectKey(objectKey);
        row.setSizeBytes(totalSize);
        row.setMerkleSha256(merkle);
        row.setChunkCount(chunkCount);
        row.setProvider(settings.getProvider());
        row.setAccessMode(settings.getAccessMode());
        row.setCreatedAt(now);
        row.setUpdatedAt(now);
        sysFileMapper.insert(row);
        return row.getId();
    }

    /**
     * 解析合并计划：分片有序文件列表 + 客户端声明的分片哈希。
     */
    private CompletePlan planComplete(FileUploadCompleteParam req, UploadSession session) {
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
            for (FileUploadCompletePartParam part : req.getParts()) {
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

    /**
     * 按序合并分片文件写入目标对象（覆盖写）。
     */
    private void concatParts(String key, List<Path> partFiles) {
        // 1. 确保目标父目录存在（对象 key 可含多级路径）
        // 2. 依次把每个分片文件拷入目标输出流，避免整包载入内存
        // 3. 输出流由 try-with-resources 关闭；任一分片失败即整体失败，会话仍在可重试覆盖
        Path target = storage().resolveObject(key);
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

    /**
     * 按分片 SHA-256 计算 Merkle 根（委托 Integrity 的 canonical 实现，对齐 gozero）。
     */
    private String merkleRoot(long chunkSize, List<String> partSha256) {
        return io.github.jiangbyte.light.common.storage.Integrity.merkleSha256(chunkSize, partSha256);
    }

    /**
     * 写入分片文件：先写唯一临时文件再原子改名为正式分片文件。
     */
    private void writePartFile(String uploadId, long partNumber, byte[] body) {
        try {
            // 1. 临时文件名带随机串，避免并发写同一分片号时互相覆盖临时文件
            Path partsDir = storage().resolveObject(partsDirKey(uploadId));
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

    /**
     * 列出会话下已上传的正式分片文件（按分片号升序）。
     */
    private List<Path> listPartFiles(String uploadId) {
        Path partsDir = storage().resolveObject(partsDirKey(uploadId));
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

    /**
     * 从分片文件名解析分片号（非法文件名兜底为最大值，排序时沉底且不会被合并选中）。
     */
    private static long partNumberOf(Path path) {
        String name = path.getFileName().toString();
        try {
            return Long.parseLong(name.substring(0, name.length() - PART_SUFFIX.length()));
        } catch (NumberFormatException ex) {
            return Long.MAX_VALUE;
        }
    }

    /**
     * 分片摘要：文件大小与 SHA-256。
     */
    private PartDigest partDigest(Path part) {
        try (InputStream in = Files.newInputStream(part)) {
            return new PartDigest(Files.size(part), DigestUtil.sha256Hex(in));
        } catch (IOException ex) {
            log.error("读取分片失败, file={}", part, ex);
            throw BizException.system("读取分片失败");
        }
    }

    /**
     * 校验可选的分片大小与分片 SHA-256 声明（格式层面）。
     */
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

    /**
     * 加载上传会话；不存在按 404 处理（abort/complete 后的会话均视为不存在）。
     */
    private UploadSession loadSession(String uploadId) {
        Path file = storage().resolveObject(sessionFileKey(uploadId));
        if (!Files.exists(file)) {
            throw BizException.of(404, "上传会话不存在");
        }
        try {
            return objectMapper.readValue(file.toFile(), UploadSession.class);
        } catch (Exception ex) {
            // Jackson 3 读写抛运行时异常，统一收口为业务可读错误
            log.error("读取上传会话失败, uploadId={}", uploadId, ex);
            throw BizException.system("读取上传会话失败");
        }
    }

    /**
     * 持久化上传会话。
     */
    private void saveSession(String uploadId, UploadSession session) {
        try {
            byte[] json = objectMapper.writeValueAsBytes(session);
            storage().putBytes(sessionFileKey(uploadId), json);
        } catch (Exception ex) {
            log.error("写入上传会话失败, uploadId={}", uploadId, ex);
            throw BizException.system("初始化上传会话失败");
        }
    }

    /**
     * 校验会话处于上传中、未过期且 object_key 与会话记录一致。
     */
    private UploadSession requireActiveSession(String uploadId, String objectKey) {
        UploadSession session = loadSession(uploadId);
        if (!session.getKey().equals(objectKey)) {
            throw BizException.badRequest("object_key 与上传会话不一致");
        }
        // 过期会话拒绝继续分片/合并（对齐 gozero ExpireAt 校验）
        if (session.getExpireAt() > 0 && Instant.now().getEpochSecond() > session.getExpireAt()) {
            throw BizException.badRequest("上传会话已过期");
        }
        return session;
    }

    /**
     * 校验会话归属当前登录用户（防越权操作他人上传会话）。
     */
    private UploadSession requireOwnedSession(String uploadId, String objectKey) {
        UploadSession session = requireActiveSession(uploadId, requireKey(objectKey));
        if (session.getUserId() != SaTokenKits.SYSTEM.getLoginIdAsLong()) {
            throw BizException.forbidden("无权操作该上传会话");
        }
        return session;
    }

    /**
     * 校验并规范业务 key：非空、不占用隐藏前缀、不含路径穿越。
     */
    private String requireKey(String key) {
        // 1. 非空校验
        if (StrUtil.isBlank(key)) {
            throw BizException.badRequest("object_key 不能为空");
        }
        // 2. 首段以 . 开头的 key 保留给内部目录（.uploads），避免与业务对象混淆
        if (key.startsWith(".")) {
            throw BizException.badRequest("object_key 不能使用保留前缀");
        }
        // 3. 路径穿越在入口即拒绝（存储层 resolveObject 亦有兜底）
        if (key.contains("..")) {
            throw BizException.badRequest("object_key 非法");
        }
        return key;
    }

    /**
     * 校验 upload_id 非空。
     */
    private String requireUploadId(String uploadId) {
        if (StrUtil.isBlank(uploadId)) {
            throw BizException.badRequest("upload_id 不能为空");
        }
        return uploadId;
    }

    /**
     * 校验分片体非空。
     */
    private void requirePartBody(byte[] body) {
        if (body == null || body.length == 0) {
            throw BizException.badRequest("分片内容不能为空");
        }
    }

    /**
     * 解析并校验分片号：必须为 [1, maxParts] 内的整数。
     */
    private long parsePartNumber(Long partNumber, long maxParts) {
        if (partNumber == null) {
            throw BizException.badRequest("part_number 不能为空");
        }
        long number = partNumber;
        if (number < 1 || number > maxParts) {
            throw BizException.badRequest("part_number 超出范围");
        }
        return number;
    }

    private long parsePartNumber(String partNumber, long maxParts) {
        long number = parseLong(partNumber, "part_number");
        if (number < 1 || number > maxParts) {
            throw BizException.badRequest("part_number 超出范围");
        }
        return number;
    }

    /**
     * 解析数字字符串（数字字符串约定的站内转换入口），失败时按业务错误拒绝。
     */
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

    /**
     * 会话目录 key：.uploads/{uploadId}
     */
    private String sessionDirKey(String uploadId) {
        return UPLOAD_PREFIX + requireUploadId(uploadId);
    }

    /**
     * 会话描述文件 key：.uploads/{uploadId}/session.json
     */
    private String sessionFileKey(String uploadId) {
        return sessionDirKey(uploadId) + "/" + SESSION_FILE;
    }

    /**
     * 分片目录 key：.uploads/{uploadId}/parts
     */
    private String partsDirKey(String uploadId) {
        return sessionDirKey(uploadId) + "/" + PARTS_DIR;
    }

    /**
     * 分片文件 key：.uploads/{uploadId}/parts/{n}.bin
     */
    private String partKey(String uploadId, long partNumber) {
        return partsDirKey(uploadId) + "/" + partNumber + PART_SUFFIX;
    }

    /**
     * 分片摘要载体
     */
    private record PartDigest(long size, String sha256) {
    }

    /**
     * 合并计划载体：有序分片文件 + 客户端声明哈希
     */
    private record CompletePlan(List<Path> partFiles, Map<Long, String> declaredSha) {
    }

    /**
     * 上传会话 → 新建 sys_file 行（仅映射归属与会话键字段）。
     */
    private SysFile newSysFileFromSession(UploadSession session) {
        SysFile row = new SysFile();
        applyUploadSession(session, row, true);
        return row;
    }

    /**
     * 用上传会话覆盖 sys_file 的归属字段（object_key、文件名、业务归属等）。
     */
    private void applyUploadSession(UploadSession session, SysFile target, boolean setCreatedBy) {
        target.setObjectKey(session.getKey());
        target.setOriginalName(session.getOriginalName());
        target.setContentType(session.getContentType());
        target.setBizType(session.getBizType());
        target.setBizId(session.getBizId());
        target.setUpdatedBy(session.getUserId());
        if (setCreatedBy) {
            target.setCreatedBy(session.getUserId());
        }
    }

}
