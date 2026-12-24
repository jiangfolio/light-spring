package io.github.jiangbyte.light.system.domain.file.service;

import io.github.jiangbyte.light.system.domain.file.model.UploadSession;

import java.time.LocalDateTime;

/**
 * 文件领域服务：上传初始化、分片、完成/取消的纯业务规则与不变量。
 */
public interface IFileService {

    /** 原始文件名：非空且不超过 255 字符。 */
    void validateOriginalName(String originalName);

    /** Content-Type 长度不超过 128 字符。 */
    void validateContentType(String contentType);

    /** 上传类型白名单：危险 MIME/扩展名拦截 + storage.allowed_extensions 校验。 */
    void validateAllowedType(String originalName, String contentType, String allowedExtensions);

    /** 业务类型归一化：空值回落 sys，并校验 [a-zA-Z0-9_-]{1,64} 形态。 */
    String normalizeBizType(String bizType);

    /** 业务关联 ID：空回落 0。 */
    long parseBizId(Long bizId);

    /** 校验并返回业务对象 key（非空、非隐藏前缀、无路径穿越）。 */
    String requireKey(String key);

    /** 校验 upload_id 非空。 */
    String requireUploadId(String uploadId);

    /** 解析并校验分片号：必须为 [1, maxParts] 内的整数。 */
    long parsePartNumber(Long partNumber, long maxParts);

    /** 从路径片段等字符串解析分片号。 */
    long parsePartNumber(String partNumber, long maxParts);

    /** 分片内容非空。 */
    void requirePartBody(byte[] body);

    /** 分片大小不超过 chunk_size。 */
    void validatePartSize(byte[] body, long chunkSize);

    /** 校验可选的分片大小与分片 SHA-256 声明。 */
    void validateOptionalPartClaim(String size, String chunkSha256, long chunkSizeLimit);

    /** 磁盘会话必须 object_key 一致且未过期。 */
    UploadSession assertActiveSession(UploadSession session, String objectKey);

    /** 磁盘会话必须归属当前用户。 */
    UploadSession assertOwnedSession(UploadSession session, String objectKey, long userId);

    /** DB 会话必须处于上传中。 */
    void assertUploading(Integer status);

    /** DB 会话未过期。 */
    void assertNotExpired(LocalDateTime expireAt);

    /** 客户端声明 Merkle 时必须与计算结果一致。 */
    void assertMerkleMatches(String declared, String computed);
}
