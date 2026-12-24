package io.github.jiangbyte.light.portal.modular.auth.result;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 国密公钥响应。
 */
@Data
@Schema(description = "国密公钥响应")
public class PublicKeyResult {

    /**
     * SM2 公钥（十六进制）
     */
    @Schema(description = "SM2 公钥（十六进制）")
    private String publicKey;
}
