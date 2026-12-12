package io.github.jiangbyte.light.portal.modular.auth.dto;

import lombok.Data;

/**
 * 国密公钥响应。
 */
@Data
public class PublicKeyResp {

    /**
     * SM2 公钥（十六进制）
     */
    private String publicKey;
}
