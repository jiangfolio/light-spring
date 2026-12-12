package io.github.jiangbyte.light.system.cases.file.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.infrastructure.storage.StorageManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/**
 * 签名 URL 直通端点：承接 LocalObjectStorage.signUrl 生成的 PUT/GET 请求。 签名覆盖 method + key +
 * expires，过期或伪造直接拒绝；PUT 的 key 指向哪个对象就写哪个对象。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileSignedCase implements IFileSignedCase {

    private final StorageManager storageManager;
    private final IFileUploadCase fileUploadCase;
    private final IFileDownloadCase fileDownloadCase;

    /**
     * 签名 PUT：验签通过后写入对象（分片路径走分片写入逻辑）。
     */
    @Override
    public ApiResponse<Void> put(String key, String expires, String method, String sig, byte[] body) {
        // S3 直传走对象存储预签名 URL，不经本端点
        if (storageManager.isS3()) {
            throw BizException.forbidden("当前存储不支持签名直通端点");
        }
        // 1. 缺签直接 403（对齐 gozero；勿因 Spring 必填参数变成 400）
        requireSignature(expires, method, sig);
        // 2. method 必须与实际请求动词一致，防止 PUT 签名被挪用为 GET 读取
        requireMethod(method, "PUT");
        // 3. 校验 HMAC 签名（过期/篡改在存储层验签时拒绝）
        verify(key, expires, "PUT", sig);
        // 4. 分片路径（.uploads/…）走会话校验 + 原子写入；其余按通用对象覆盖写入
        requirePartBody(body);
        if (!fileUploadCase.writeSignedPartIfMatch(key, body)) {
            storageManager.store().putBytes(key, body);
        }
        log.info("签名上传完成, key={}, size={}", key, body.length);
        return ApiResponse.ok();
    }

    /**
     * 签名 GET：验签通过后流式返回对象内容。
     */
    @Override
    public ResponseEntity<Resource> get(String key, String expires, String method, String sig) {
        // S3 下载走预签名直链，不经本端点
        if (storageManager.isS3()) {
            throw BizException.of(404, "文件不存在");
        }
        // 1. 缺签直接 403
        requireSignature(expires, method, sig);
        // 2. method 必须与实际请求动词一致，防止 GET 签名被挪用为 PUT 写入
        requireMethod(method, "GET");
        // 3. 校验 HMAC 签名
        verify(key, expires, "GET", sig);
        // 4. 复用下载链路以内联形态流式返回
        return fileDownloadCase.stream(key, false);
    }

    /**
     * 签名三件套缺一不可。
     */
    private void requireSignature(String expires, String method, String sig) {
        if (StrUtil.isBlank(expires) || StrUtil.isBlank(method) || StrUtil.isBlank(sig)) {
            throw BizException.forbidden("缺少签名参数");
        }
    }

    /**
     * 校验 query 中的 method 与实际请求动词一致。
     */
    private void requireMethod(String method, String expected) {
        if (!expected.equalsIgnoreCase(StrUtil.trimToEmpty(method))) {
            throw BizException.forbidden("method 与请求不匹配");
        }
    }

    /**
     * 解析 expires 并交给存储层验签（过期/无效签名统一 403）。
     */
    private void verify(String key, String expires, String method, String sig) {
        long expiresAt = parseExpires(expires);
        storageManager.store().verifySignature(method, key, expiresAt, sig);
    }

    /**
     * 解析 expires 数字字符串。
     */
    private long parseExpires(String expires) {
        if (StrUtil.isBlank(expires)) {
            throw BizException.badRequest("expires 不能为空");
        }
        try {
            return Long.parseLong(expires.trim());
        } catch (NumberFormatException ex) {
            throw BizException.badRequest("expires 无效");
        }
    }

    /**
     * 校验请求体非空。
     */
    private void requirePartBody(byte[] body) {
        if (body == null || body.length == 0) {
            throw BizException.badRequest("请求体不能为空");
        }
    }
}
