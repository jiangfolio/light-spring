package io.github.jiangbyte.light.infrastructure.security.crypto;

import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.BCUtil;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.SM2;
import io.github.jiangbyte.light.types.exception.BizException;

import java.security.Security;

import org.bouncycastle.crypto.engines.SM2Engine;
import org.bouncycastle.crypto.params.ECPrivateKeyParameters;
import org.bouncycastle.crypto.params.ECPublicKeyParameters;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

/**
 * SM2 传输密码加解密（私钥为 32 字节十六进制）。
 */
public class Sm2PasswordCipher {

    static {
        if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
    }

    private final SM2 sm2;
    private final String publicKeyHex;

    public Sm2PasswordCipher(String privateKeyHex) {
        if (StrUtil.isBlank(privateKeyHex)) {
            throw new IllegalArgumentException("SM2 私钥不能为空");
        }
        String priv = privateKeyHex.trim();
        ECPrivateKeyParameters privateParams = BCUtil.toSm2Params(priv);
        ECPublicKeyParameters publicParams =
                new ECPublicKeyParameters(
                        privateParams.getParameters().getG().multiply(privateParams.getD()),
                        privateParams.getParameters());
        this.sm2 = new SM2(privateParams, publicParams);
        this.sm2.setMode(SM2Engine.Mode.C1C3C2);
        this.publicKeyHex = HexUtil.encodeHexStr(publicParams.getQ().getEncoded(false));
    }

    public String publicKeyHex() {
        return publicKeyHex;
    }

    /**
     * 解密前端 SM2 密文；非密文形态时按明文返回（本地演示兼容）。
     */
    public String decryptPassword(String cipherOrPlain) {
        if (StrUtil.isBlank(cipherOrPlain)) {
            throw BizException.badRequest("密码不能为空");
        }
        String raw = cipherOrPlain.trim();
        if (raw.length() < 64 || !raw.matches("(?i)^[0-9a-f]+$")) {
            return raw;
        }
        try {
            return sm2.decryptStr(raw, KeyType.PrivateKey);
        } catch (Exception ex) {
            throw BizException.badRequest("密码解密失败");
        }
    }
}
