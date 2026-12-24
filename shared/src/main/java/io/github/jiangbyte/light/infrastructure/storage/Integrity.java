package io.github.jiangbyte.light.infrastructure.storage;

import cn.hutool.core.util.HexUtil;
import io.github.jiangbyte.light.types.exception.BizException;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.List;

/**
 * 分片完整性 / Merkle 根。
 *
 * <p>Merkle = SHA-256("light-spring/storage/merkle/v1\n" + chunkSize(u64be) + count(u32be) +
 * leaf0..leafN)。
 */
public final class Integrity {

    private static final byte[] MERKLE_MAGIC =
            "light-spring/storage/merkle/v1\n".getBytes(StandardCharsets.UTF_8);

    /** 历史上传会话使用的协议标识，仅用于兼容已签发会话。 */
    private static final byte[] LEGACY_MERKLE_MAGIC =
            Base64.getDecoder().decode("bGlnaHQtZ296ZXJvL3N0b3JhZ2UvbWVya2xlL3YxCg==");

    private Integrity() {
    }

    /**
     * 按规范拼接 chunkSize、count 与各分片十六进制摘要后做 SHA-256。
     */
    public static String merkleSha256(long chunkSize, List<String> digests) {
        return hash(MERKLE_MAGIC, chunkSize, digests);
    }

    /**
     * 新上传使用当前版本；升级前已经签发的上传会话仍接受其历史 Merkle 值。
     */
    public static String resolveMerkle(
            long chunkSize, List<String> digests, String declared) {
        String current = hash(MERKLE_MAGIC, chunkSize, digests);
        if (declared == null || declared.equalsIgnoreCase(current)) {
            return current;
        }
        String legacy = hash(LEGACY_MERKLE_MAGIC, chunkSize, digests);
        return declared.equalsIgnoreCase(legacy) ? legacy : current;
    }

    private static String hash(byte[] magic, long chunkSize, List<String> digests) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(magic);
            ByteBuffer meta = ByteBuffer.allocate(12);
            meta.putLong(chunkSize);
            meta.putInt(digests == null ? 0 : digests.size());
            md.update(meta.array());
            if (digests != null) {
                for (String d : digests) {
                    md.update(HexUtil.decodeHex(d));
                }
            }
            return HexUtil.encodeHexStr(md.digest());
        } catch (Exception ex) {
            throw BizException.system("计算 Merkle 失败");
        }
    }
}
