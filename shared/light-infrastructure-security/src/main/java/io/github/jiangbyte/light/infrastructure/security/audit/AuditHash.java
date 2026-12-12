package io.github.jiangbyte.light.infrastructure.security.audit;

import cn.hutool.core.util.HexUtil;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import org.bouncycastle.crypto.digests.SM3Digest;

/**
 * 审计链哈希（纯算法，供 system/portal 共用；对齐 gozero common/audit seal/hash）。
 *
 * <p>V2：长度前缀编码（大端 8 字节长度 + 原文），prevHash 末位、不含 createdAt； V1：旧「|」拼接（prevHash 末位），仅用于历史行兼容校验。
 */
public final class AuditHash {

    private AuditHash() {
    }

    /**
     * 登录行 V2 哈希：userId|username|ip|userAgent|result|message|prevHash（长度前缀）。
     */
    public static String loginV2(
            String userId,
            String username,
            String ip,
            String userAgent,
            String result,
            String message,
            String prevHash) {
        return hashFields(
                n(userId), n(username), n(ip), n(userAgent), n(result), n(message), n(prevHash));
    }

    /**
     * 操作行 V2
     * 哈希：userId|username|module|action|method|path|reqBody|ip|latencyMs|result|message|prevHash。
     */
    public static String operV2(
            String userId,
            String username,
            String module,
            String action,
            String method,
            String path,
            String reqBody,
            String ip,
            String latencyMs,
            String result,
            String message,
            String prevHash) {
        return hashFields(
                n(userId),
                n(username),
                n(module),
                n(action),
                n(method),
                n(path),
                n(reqBody),
                n(ip),
                n(latencyMs),
                n(result),
                n(message),
                n(prevHash));
    }

    /**
     * 登录行 V1（历史兼容）：「|」拼接，prevHash 末位，不含 createdAt。
     */
    public static String loginV1(
            String userId,
            String username,
            String ip,
            String userAgent,
            String result,
            String message,
            String prevHash) {
        return sm3Hex(
                String.join(
                        "|", n(userId), n(username), n(ip), n(userAgent), n(result), n(message), n(prevHash)));
    }

    /**
     * 操作行 V1（历史兼容）。
     */
    public static String operV1(
            String userId,
            String username,
            String module,
            String action,
            String method,
            String path,
            String reqBody,
            String ip,
            String latencyMs,
            String result,
            String message,
            String prevHash) {
        return sm3Hex(
                String.join(
                        "|",
                        n(userId),
                        n(username),
                        n(module),
                        n(action),
                        n(method),
                        n(path),
                        n(reqBody),
                        n(ip),
                        n(latencyMs),
                        n(result),
                        n(message),
                        n(prevHash)));
    }

    /**
     * SM3 摘要（小写 hex）。
     */
    public static String sm3Hex(String text) {
        byte[] input = n(text).getBytes(StandardCharsets.UTF_8);
        SM3Digest digest = new SM3Digest();
        digest.update(input, 0, input.length);
        byte[] out = new byte[digest.getDigestSize()];
        digest.doFinal(out, 0);
        return HexUtil.encodeHexStr(out);
    }

    /**
     * 长度前缀编码（大端 8 字节长度 + 原文）后 SM3。
     */
    private static String hashFields(String... fields) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (String field : fields) {
            byte[] bytes = n(field).getBytes(StandardCharsets.UTF_8);
            out.writeBytes(ByteBuffer.allocate(8).putLong(bytes.length).array());
            out.writeBytes(bytes);
        }
        byte[] input = out.toByteArray();
        SM3Digest digest = new SM3Digest();
        digest.update(input, 0, input.length);
        byte[] digestBytes = new byte[digest.getDigestSize()];
        digest.doFinal(digestBytes, 0);
        return HexUtil.encodeHexStr(digestBytes);
    }

    private static String n(String value) {
        return value == null ? "" : value;
    }
}
