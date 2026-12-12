package io.github.jiangbyte.light.infrastructure.storage;

import cn.hutool.core.util.HexUtil;
import io.github.jiangbyte.light.types.exception.BizException;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

/**
 * 分片完整性 / Merkle 根（对齐 gozero common/storage/integrity.go 的 canonical 方案）。
 *
 * <p>Merkle = SHA-256("light-gozero/storage/merkle/v1\n" + chunkSize(u64be) + count(u32be) +
 * leaf0..leafN)。 与 Go 端逐字节一致，保证跨语言 merkle_sha256 可互相校验。
 */
public final class Integrity {

    private static final byte[] MERKLE_MAGIC =
            "light-gozero/storage/merkle/v1\n".getBytes(StandardCharsets.UTF_8);

    private Integrity() {
    }

    /**
     * 按规范拼接 chunkSize、count 与各分片十六进制摘要后做 SHA-256。
     */
    public static String merkleSha256(long chunkSize, List<String> digests) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(MERKLE_MAGIC);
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
