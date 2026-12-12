package io.github.jiangbyte.light.infrastructure.storage;

import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.types.exception.BizException;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.AbortMultipartUploadRequest;
import software.amazon.awssdk.services.s3.model.CompleteMultipartUploadRequest;
import software.amazon.awssdk.services.s3.model.CompletedMultipartUpload;
import software.amazon.awssdk.services.s3.model.CompletedPart;
import software.amazon.awssdk.services.s3.model.CreateMultipartUploadRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.ListMultipartUploadsRequest;
import software.amazon.awssdk.services.s3.model.ListMultipartUploadsResponse;
import software.amazon.awssdk.services.s3.model.ListPartsRequest;
import software.amazon.awssdk.services.s3.model.ListPartsResponse;
import software.amazon.awssdk.services.s3.model.MultipartUpload;
import software.amazon.awssdk.services.s3.model.ObjectCannedACL;
import software.amazon.awssdk.services.s3.model.Part;
import software.amazon.awssdk.services.s3.model.UploadPartRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedUploadPartRequest;
import software.amazon.awssdk.services.s3.presigner.model.UploadPartPresignRequest;

/**
 * S3/MinIO 兼容对象存储（对齐 gozero common/storage/s3_store.go）。
 *
 * <p>仅支持直传：Initiate 创建 multipart，PreparePart 下发 UploadPart 预签名 URL（带 checksum），Complete 以服务端
 * ListParts 事实为准交叉校验。服务端不接收分片流（ServerPutPart=false）。
 */
@Slf4j
public class S3ObjectStorage {

    private final StorageSettings settings;
    private final S3Client client;
    private final S3Presigner presigner;
    private final String bucket;

    public S3ObjectStorage(StorageSettings settings) {
        this.settings = settings;
        this.bucket = settings.getS3Bucket();
        try {
            StaticCredentialsProvider creds =
                    StaticCredentialsProvider.create(
                            AwsBasicCredentials.create(settings.getS3AccessKey(), settings.getS3SecretKey()));
            S3Configuration conf =
                    S3Configuration.builder().pathStyleAccessEnabled(settings.isS3ForcePathStyle()).build();
            var clientBuilder =
                    S3Client.builder()
                            .region(Region.of(StrUtil.blankToDefault(settings.getS3Region(), "us-east-1")))
                            .credentialsProvider(creds)
                            .serviceConfiguration(conf);
            var presignBuilder =
                    S3Presigner.builder()
                            .region(Region.of(StrUtil.blankToDefault(settings.getS3Region(), "us-east-1")))
                            .credentialsProvider(creds)
                            .serviceConfiguration(conf);
            if (StrUtil.isNotBlank(settings.getS3Endpoint())) {
                URI endpoint = URI.create(settings.getS3Endpoint().trim());
                clientBuilder.endpointOverride(endpoint);
                presignBuilder.endpointOverride(endpoint);
            }
            this.client = clientBuilder.build();
            this.presigner = presignBuilder.build();
        } catch (Exception ex) {
            throw BizException.system("初始化 S3 客户端失败: " + ex.getMessage());
        }
    }

    public StorageSettings settings() {
        return settings;
    }

    public String provider() {
        return StorageKeys.PROVIDER_S3;
    }

    public String accessMode() {
        return settings.getAccessMode();
    }

    public long chunkSize() {
        return settings.getChunkSizeBytes();
    }

    public int maxParts() {
        return settings.maxParts();
    }

    /**
     * 创建 multipart 上传会话，返回 S3 uploadId。
     */
    public String initiate(String key, String contentType) {
        try {
            CreateMultipartUploadRequest.Builder rb =
                    CreateMultipartUploadRequest.builder().bucket(bucket).key(key);
            if (StrUtil.isNotBlank(contentType)) {
                rb.contentType(contentType);
            }
            if (settings.isPublicAccess()) {
                rb.acl(ObjectCannedACL.PUBLIC_READ);
            }
            String uploadId = client.createMultipartUpload(rb.build()).uploadId();
            if (StrUtil.isBlank(uploadId)) {
                throw BizException.system("创建 S3 上传会话失败");
            }
            return uploadId;
        } catch (SdkException ex) {
            throw BizException.system("创建 S3 上传会话失败: " + ex.getMessage());
        }
    }

    /**
     * 分片准备结果。
     */
    public record PartPrep(String uploadUrl, Map<String, String> headers, long expiresAtEpochSec) {
    }

    /**
     * 已确认分片。
     */
    public record PartResult(int partNumber, long size, String sha256, String etag) {
    }

    /**
     * 已完成对象元信息。
     */
    public record ObjectInfo(String key, long size, String merkleSha256, int chunkCount) {
    }

    /**
     * 下发单分片 UploadPart 预签名 URL（带 checksum）。
     */
    public PartPrep preparePart(
            String key, String uploadId, int partNumber, String chunkSha256, Long size) {
        if (StrUtil.isBlank(uploadId)) {
            throw BizException.of(404, "上传会话不存在");
        }
        if (partNumber < 1 || partNumber > maxParts()) {
            throw BizException.badRequest("part_number 超出范围");
        }
        if (StrUtil.isBlank(chunkSha256) || !chunkSha256.matches("[0-9a-fA-F]{64}")) {
            throw BizException.badRequest("S3 分片需提供 chunk_sha256");
        }
        if (size != null && size > 0 && size > chunkSize()) {
            throw BizException.badRequest("分片超过 chunk_size 上限");
        }
        String checksumB64 = Base64.getEncoder().encodeToString(HexUtil.decodeHex(chunkSha256));
        long ttl = presignTtl();
        try {
            UploadPartRequest partRequest =
                    UploadPartRequest.builder()
                            .bucket(bucket)
                            .key(key)
                            .uploadId(uploadId)
                            .partNumber(partNumber)
                            .checksumSHA256(checksumB64)
                            .build();
            PresignedUploadPartRequest pre =
                    presigner.presignUploadPart(
                            UploadPartPresignRequest.builder()
                                    .signatureDuration(Duration.ofSeconds(ttl))
                                    .uploadPartRequest(partRequest)
                                    .build());
            return new PartPrep(
                    pre.url().toString(),
                    Map.of("Content-Type", "application/octet-stream", "x-amz-checksum-sha256", checksumB64),
                    Instant.now().getEpochSecond() + ttl);
        } catch (SdkException ex) {
            throw BizException.system("下发 S3 分片地址失败: " + ex.getMessage());
        }
    }

    /**
     * 列出已上传分片（服务端事实）。
     */
    public List<PartResult> listParts(String key, String uploadId) {
        List<PartResult> out = new ArrayList<>();
        Integer marker = null;
        try {
            while (true) {
                final Integer partNumberMarker = marker;
                ListPartsResponse resp =
                        client.listParts(
                                ListPartsRequest.builder()
                                        .bucket(bucket)
                                        .key(key)
                                        .uploadId(uploadId)
                                        .partNumberMarker(partNumberMarker)
                                        .build());
                for (Part p : resp.parts()) {
                    String etag = p.eTag() == null ? "" : p.eTag().replace("\"", "");
                    String sha = "";
                    if (StrUtil.isNotBlank(p.checksumSHA256())) {
                        try {
                            byte[] raw = Base64.getDecoder().decode(p.checksumSHA256());
                            if (raw.length == 32) {
                                sha = HexUtil.encodeHexStr(raw);
                            }
                        } catch (Exception ex) {
                            // 校验和解析失败按空处理，交由 Complete 交叉校验报错
                            log.debug("解析 S3 分片 checksum 失败: {}", ex.getMessage());
                        }
                    }
                    out.add(
                            new PartResult(
                                    p.partNumber() == null ? 0 : p.partNumber(),
                                    p.size() == null ? 0 : p.size(),
                                    sha,
                                    etag));
                }
                if (!Boolean.TRUE.equals(resp.isTruncated())) {
                    break;
                }
                marker = resp.nextPartNumberMarker();
            }
            return out;
        } catch (SdkException ex) {
            throw BizException.system("列出 S3 分片失败: " + ex.getMessage());
        }
    }

    /**
     * 完成 multipart：以 ListParts 事实为准交叉校验客户端声明，再 CompleteMultipartUpload。
     */
    public ObjectInfo complete(
            String key, String uploadId, List<PartResult> claimed, String expectMerkle) {
        if (claimed == null || claimed.isEmpty()) {
            throw BizException.badRequest("分片参数不完整");
        }
        List<PartResult> server = listParts(key, uploadId);
        if (server.isEmpty()) {
            throw BizException.badRequest("无已上传分片");
        }
        server.sort((a, b) -> Integer.compare(a.partNumber(), b.partNumber()));
        // 客户端声明去重
        java.util.Map<Integer, PartResult> claimMap = new java.util.HashMap<>();
        for (PartResult p : claimed) {
            if (p.partNumber() <= 0 || claimMap.putIfAbsent(p.partNumber(), p) != null) {
                throw BizException.badRequest("parts.part_number 无效或重复");
            }
        }
        if (claimMap.size() != server.size()) {
            throw BizException.badRequest("客户端与服务端分片数量不一致");
        }
        // 分片大小以首片为准（多片时即原 chunk_size），避免热改配置卡死进行中的上传
        long chunk = chunkSize();
        if (server.size() > 1 && server.get(0).size() > 0) {
            chunk = server.get(0).size();
        }
        List<String> digests = new ArrayList<>(server.size());
        List<CompletedPart> completed = new ArrayList<>(server.size());
        long total = 0;
        for (int i = 0; i < server.size(); i++) {
            PartResult p = server.get(i);
            if (p.partNumber() != i + 1) {
                throw BizException.badRequest("分片缺失: " + (i + 1));
            }
            if (i < server.size() - 1 && p.size() != chunk) {
                throw BizException.badRequest("非末片大小不符: " + (i + 1));
            }
            if (StrUtil.isBlank(p.etag())) {
                throw BizException.badRequest("分片 ETag 缺失: " + (i + 1));
            }
            if (StrUtil.isBlank(p.sha256())) {
                throw BizException.badRequest("分片 sha256 缺失: " + (i + 1));
            }
            PartResult claim = claimMap.get(i + 1);
            if (claim.size() > 0 && claim.size() != p.size()) {
                throw BizException.badRequest("分片 " + (i + 1) + " 大小不一致");
            }
            if (StrUtil.isNotBlank(claim.etag())
                    && !claim.etag().replace("\"", "").equalsIgnoreCase(p.etag())) {
                throw BizException.badRequest("分片 " + (i + 1) + " ETag 不一致");
            }
            if (StrUtil.isNotBlank(claim.sha256()) && !claim.sha256().equalsIgnoreCase(p.sha256())) {
                throw BizException.badRequest("分片 " + (i + 1) + " sha256 不一致");
            }
            total += p.size();
            digests.add(p.sha256());
            String checksumB64 = Base64.getEncoder().encodeToString(HexUtil.decodeHex(p.sha256()));
            completed.add(
                    CompletedPart.builder()
                            .partNumber(p.partNumber())
                            .eTag(p.etag())
                            .checksumSHA256(checksumB64)
                            .build());
        }
        if (total > settings.getMaxObjectBytes()) {
            throw BizException.badRequest("对象超过大小上限");
        }
        String merkle = Integrity.merkleSha256(chunk, digests);
        if (StrUtil.isNotBlank(expectMerkle) && !expectMerkle.equalsIgnoreCase(merkle)) {
            throw BizException.badRequest("merkle_sha256 校验不一致");
        }
        try {
            client.completeMultipartUpload(
                    CompleteMultipartUploadRequest.builder()
                            .bucket(bucket)
                            .key(key)
                            .uploadId(uploadId)
                            .multipartUpload(CompletedMultipartUpload.builder().parts(completed).build())
                            .build());
        } catch (SdkException ex) {
            throw BizException.system("完成 S3 上传失败: " + ex.getMessage());
        }
        return new ObjectInfo(key, total, merkle, digests.size());
    }

    public void abort(String key, String uploadId) {
        try {
            client.abortMultipartUpload(
                    AbortMultipartUploadRequest.builder().bucket(bucket).key(key).uploadId(uploadId).build());
        } catch (SdkException ex) {
            // 会话可能已不存在，忽略
        }
    }

    public String presignGet(String key, Duration ttl) {
        if (!settings.isPublicAccess()) {
            // private 模式才下发预签名
        }
        Duration d =
                ttl == null || ttl.isZero() || ttl.isNegative() ? Duration.ofSeconds(presignTtl()) : ttl;
        try {
            PresignedGetObjectRequest pre =
                    presigner.presignGetObject(
                            GetObjectPresignRequest.builder()
                                    .signatureDuration(d)
                                    .getObjectRequest(GetObjectRequest.builder().bucket(bucket).key(key).build())
                                    .build());
            return pre.url().toString();
        } catch (SdkException ex) {
            throw BizException.system("下发 S3 下载地址失败: " + ex.getMessage());
        }
    }

    public ObjectInfo head(String key) {
        try {
            var resp = client.headObject(HeadObjectRequest.builder().bucket(bucket).key(key).build());
            return new ObjectInfo(key, resp.contentLength() == null ? 0 : resp.contentLength(), "", 0);
        } catch (SdkException ex) {
            throw BizException.of(404, "文件不存在");
        }
    }

    /**
     * 读取对象字节（用于服务端直接返回，如头像流）；不存在返回 404 业务错误。
     */
    public byte[] getBytes(String key) {
        try {
            return client
                    .getObject(GetObjectRequest.builder().bucket(bucket).key(key).build())
                    .readAllBytes();
        } catch (Exception ex) {
            throw BizException.of(404, "文件不存在");
        }
    }

    public boolean exists(String key) {
        try {
            client.headObject(HeadObjectRequest.builder().bucket(bucket).key(key).build());
            return true;
        } catch (SdkException ex) {
            return false;
        }
    }

    public void delete(String key) {
        try {
            client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(key).build());
        } catch (SdkException ex) {
            throw BizException.system("删除 S3 对象失败: " + ex.getMessage());
        }
    }

    /**
     * 清理过期未完成 multipart（对齐 gozero GCExpired）。
     */
    public int gcExpired(long nowEpochSec) {
        long cutoff = nowEpochSec - Math.max(settings.getUploadExpireSeconds(), 60);
        int removed = 0;
        String keyMarker = null;
        String uploadIdMarker = null;
        try {
            while (true) {
                ListMultipartUploadsResponse resp =
                        client.listMultipartUploads(
                                ListMultipartUploadsRequest.builder()
                                        .bucket(bucket)
                                        .keyMarker(keyMarker)
                                        .uploadIdMarker(uploadIdMarker)
                                        .build());
                for (MultipartUpload u : resp.uploads()) {
                    if (u.initiated() != null && u.initiated().getEpochSecond() < cutoff) {
                        try {
                            client.abortMultipartUpload(
                                    AbortMultipartUploadRequest.builder()
                                            .bucket(bucket)
                                            .key(u.key())
                                            .uploadId(u.uploadId())
                                            .build());
                            removed++;
                        } catch (SdkException ex) {
                            // 单个失败不影响其余
                            log.debug("清理过期 S3 multipart 失败 key={}: {}", u.key(), ex.getMessage());
                        }
                    }
                }
                if (!Boolean.TRUE.equals(resp.isTruncated())) {
                    break;
                }
                keyMarker = resp.nextKeyMarker();
                uploadIdMarker = resp.nextUploadIdMarker();
            }
        } catch (SdkException ex) {
            return removed;
        }
        return removed;
    }

    private long presignTtl() {
        long sec = settings.getS3PresignExpireSeconds();
        return sec > 0 ? sec : StorageKeys.DEFAULT_S3_PRESIGN_EXPIRE_SECONDS;
    }
}
