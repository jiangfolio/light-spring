package io.github.jiangbyte.light.portal.modular.auth.result;

import lombok.Data;

/**
 * 国密公钥响应。
 */
@Data
public class PublicKeyResult {

    /**
     * SM2 公钥（十六进制）
     */
    private String publicKey;
}
